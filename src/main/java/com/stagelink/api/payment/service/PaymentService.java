package com.stagelink.api.payment.service;

import com.stagelink.api.member.entity.Member;
import com.stagelink.api.member.repository.MemberRepository;
import com.stagelink.api.payment.dto.PaymentDTO;
import com.stagelink.api.payment.dto.PaymentHistoryDTO;
import com.stagelink.api.payment.dto.PaymentFailRequestDTO;
import com.stagelink.api.payment.dto.PaymentRequestDTO;
import com.stagelink.api.payment.dto.PaymentConfirmRequestDTO;
import com.stagelink.api.payment.dto.TossPaymentResponseDTO;
import com.stagelink.api.payment.entity.Payment;
import com.stagelink.api.payment.entity.PaymentHistory;
import com.stagelink.api.payment.repository.PaymentRepository;
import com.stagelink.api.payment.repository.PaymentHistoryRepository;
import com.stagelink.api.performance.entity.PerformanceSession;
import com.stagelink.api.performance.service.PerformanceService;
import com.stagelink.api.reservation.entity.Reservation;
import com.stagelink.api.reservation.entity.ReservationItem;
import com.stagelink.api.reservation.entity.SessionSeat;
import com.stagelink.api.reservation.repository.ReservationRepository;
import com.stagelink.api.reservation.repository.ReservationItemRepository;
import com.stagelink.api.reservation.repository.SessionSeatRepository;
import com.stagelink.api.ticket.service.TicketService;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;
import java.net.http.HttpClient;
import java.security.Principal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

// 기존 좌석 선점 예매 주문의 토스페이먼츠 테스트 결제를 처리한다.
// payment 및 payment_history의 상태 변경과 외부 API 호출을 분리한다.
@Service
@RequiredArgsConstructor
public class PaymentService {
    private final MemberRepository memberRepository;
    private final ReservationRepository reservationRepository;
    private final ReservationItemRepository reservationItemRepository;
    private final SessionSeatRepository sessionSeatRepository;
    private final PaymentRepository paymentRepository;
    private final PaymentHistoryRepository paymentHistoryRepository;
    private final PerformanceService performanceService;
    private final TicketService ticketService;
    private final PlatformTransactionManager transactionManager;

    @Value("${toss.payments.success-url}")
    private String successUrl;
    @Value("${toss.payments.fail-url}")
    private String failUrl;
    @Value("${toss.payments.maintenance.enabled}")
    private boolean maintenanceEnabled;
    @Value("${toss.payments.maintenance.start}")
    private String maintenanceStart;
    @Value("${toss.payments.maintenance.end}")
    private String maintenanceEnd;
    @Value("${toss.payments.maintenance.zone}")
    private String maintenanceZone;
    @Value("${toss.payments.secret-key}")
    private String secretKey;
    @Value("${toss.payments.base-url}")
    private String baseUrl;
    @Value("${toss.payments.connect-timeout-seconds}")
    private int connectTimeoutSeconds;
    @Value("${toss.payments.read-timeout-seconds}")
    private int readTimeoutSeconds;
    @Value("${toss.payments.recovery-wait-seconds}")
    private long recoveryWaitSeconds;
    @Value("${toss.payments.recovery-warning-minutes}")
    private long recoveryWarningMinutes;
    private RestClient tossRestClient;
    private static final String COMPENSATION_PENDING = "COMPENSATION_PENDING";
    private static final System.Logger LOG = System.getLogger(PaymentService.class.getName());

    // 테스트 키 및 공식 API 주소만 허용하고 인증정보를 출력하지 않는다.
    @PostConstruct
    private void initializeTossRestClient() {
        if (secretKey == null || !secretKey.startsWith("test_sk_")) {
            throw new IllegalStateException("토스페이먼츠 API 개별 연동 테스트 시크릿 키가 필요합니다.");
        }
        if (!"https://api.tosspayments.com".equals(baseUrl)) {
            throw new IllegalStateException("토스페이먼츠 API 주소가 올바르지 않습니다.");
        }
        HttpClient httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(connectTimeoutSeconds))
                .followRedirects(HttpClient.Redirect.NEVER).build();
        JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory(httpClient);
        requestFactory.setReadTimeout(Duration.ofSeconds(readTimeoutSeconds));
        tossRestClient = RestClient.builder().baseUrl(baseUrl).requestFactory(requestFactory)
                .defaultHeaders(headers -> headers.setBasicAuth(secretKey, "")).build();
    }

    // TX1: 기존 reservation에 대한 payment 및 REQUESTED 이력을 함께 저장한다.
    public PaymentDTO requestPayment(PaymentRequestDTO request, Principal principal) {
        return writeTransaction().execute(status -> createPayment(request, principal));
    }

    // member → reservation → payment → session_seat 순서로 잠금을 획득한다.
    private PaymentDTO createPayment(PaymentRequestDTO request, Principal principal) {
        Member member = findPaymentMember(principal, true);
        Long reservationId = Long.valueOf(request.getReservationId());

        // 좌석 선점 정책에 따라 가상계좌를 제외한 즉시결제 수단만 허용한다.
        if (!List.of("CARD", "ACCOUNT_TRANSFER", "MOBILE", "CULTURE_GIFT_CERTIFICATE",
                "BOOK_GIFT_CERTIFICATE", "GAME_GIFT_CERTIFICATE").contains(request.getPaymentMethod())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "지원하지 않는 결제수단입니다.");
        }

        Reservation reservation = reservationRepository.findByReservationId(reservationId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "예매 주문을 찾을 수 없습니다."));
        if (!member.getMemberId().equals(reservation.getMemberId())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "예매 주문을 찾을 수 없습니다.");
        }
        // payment의 회원별 멱등성 키로 동일 요청의 중복 생성을 방지한다.
        Payment existingPayment = paymentRepository.findByPayerMemberIdAndIdempotencyKey(member.getMemberId(), request.getIdempotencyKey()).orElse(null);
        if (existingPayment != null) {
            if (!reservationId.equals(existingPayment.getReservationId()) || !request.getPaymentMethod().equals(existingPayment.getPaymentMethod())) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "이미 다른 결제 요청에 사용된 멱등성 키입니다.");
            }
            Payment lockedPayment = paymentRepository.findByPaymentId(existingPayment.getPaymentId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "결제 정보를 찾을 수 없습니다."));
            return toPaymentDTO(lockedPayment);
        }
        validateMaintenance();
        validatePayableReservation(reservation);
        Payment activePayment = paymentRepository.findByReservationIdAndStatusIn(reservationId, List.of("PENDING", "APPROVED")).orElse(null);
        if (activePayment != null) {
            if ("APPROVED".equals(activePayment.getStatus())) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "이미 결제가 완료된 예매입니다.");
            }
            if (activePayment.getProviderTransactionId() != null) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "결제 승인 또는 복구가 진행 중입니다.");
            }
        }
        List<ReservationItem> items = reservationItemRepository.findByReservationIdOrderBySessionSeatIdAsc(reservationId);
        lockAndValidateSeats(reservation, items);
        Long amount = calculatePaymentAmount(items);
        validatePayableReservation(reservation);
        validateMaintenance();
        LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);
        // 미승인 결제만 FAILED로 종료하고 flush하여 조건부 UNIQUE 충돌을 방지한다.
        if (activePayment != null) {
            activePayment.setStatus("FAILED");
            activePayment.setFailureCode("PAYMENT_REPLACED");
            activePayment.setUpdatedAt(now);
            savePaymentHistory(activePayment, "FAILED", "PENDING", "FAILED", "PAYMENT_REPLACED", now);
            paymentRepository.flush();
        }
        // payment_no는 토스 orderId로 사용하며 기존 예매 주문은 변경하지 않는다.
        Payment payment = new Payment();
        payment.setPaymentNo("P-" + UUID.randomUUID().toString().replace("-", ""));
        payment.setReservationId(reservationId);
        payment.setTransferOrderId(null);
        payment.setPayerMemberId(member.getMemberId());
        payment.setPaymentMethod(request.getPaymentMethod());
        payment.setAmount(amount);
        payment.setStatus("PENDING");
        payment.setIdempotencyKey(request.getIdempotencyKey());
        payment.setProviderTransactionId(null);
        payment.setFailureCode(null);
        payment.setApprovedAt(null);
        payment.setCreatedAt(now);
        payment.setUpdatedAt(now);
        paymentRepository.save(payment);
        savePaymentHistory(payment, "REQUESTED", null, "PENDING", null, now);
        paymentHistoryRepository.flush();
        return toPaymentDTO(payment);
    }

    // TX2 커밋 후 외부 승인 API를 호출하고 TX3에서 승인 결과를 반영한다.
    public PaymentDTO confirmPayment(PaymentConfirmRequestDTO request, Principal principal) {
        Payment reference = readTransaction().execute(status -> paymentRepository.findByPaymentNo(request.getOrderId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "결제 정보를 찾을 수 없습니다.")));
        Payment payment = writeTransaction().execute(status -> preparePaymentConfirmation(request, principal, reference));
        if ("APPROVED".equals(payment.getStatus())) return toPaymentDTO(payment);
        TossPaymentResponseDTO response;
        try {
            response = callTossConfirmation(payment);
        } catch (RestClientResponseException ex) {
            // 토스가 HTTP 4xx 응답을 반환한 경우 orderId로 실제 결제 상태를 즉시 재조회한다.
            // 승인 요청의 오류만으로 결제 실패를 확정하지 않는다.
            if (ex.getStatusCode().is4xxClientError()) {
                try {
                    recoverPayment(payment);
                } catch (RuntimeException recoveryEx) {
                    // 조회 또는 DB 반영 실패 시 기존 복구 스케줄러에서 재시도한다.
                    LOG.log(System.Logger.Level.WARNING, "결제 결과 재확인 필요: payment_id=" + payment.getPaymentId());
                }

                Payment recovered = readTransaction().execute(status -> paymentRepository.findById(payment.getPaymentId()).orElseThrow());

                if ("APPROVED".equals(recovered.getStatus())) return toPaymentDTO(recovered);

                if (List.of("FAILED", "CANCELLED").contains(recovered.getStatus())) {
                    throw new ResponseStatusException(HttpStatus.CONFLICT, "결제가 승인되지 않았습니다. 결제 상태를 확인해주세요.");
                }
            }

            // 5xx 또는 실제 결제 결과를 확정하지 못한 경우 PENDING 상태를 유지한다.
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "결제 결과를 확인 중입니다.");
        } catch (RestClientException ex) {
            // 타임아웃, 연결 오류, 응답 유실 등은 기존 복구 스케줄러에서 확인한다.
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "결제 결과를 확인 중입니다.");
        }
        return writeTransaction().execute(status -> applyApprovedPayment(payment.getPaymentId(), payment.getReservationId(), response));
    }

    // TX2: reservation → payment → session_seat 잠금 후 최초 승인 권한을 확보한다.
    private Payment preparePaymentConfirmation(PaymentConfirmRequestDTO request, Principal principal, Payment foundPayment) {
        Member member = findPaymentMember(principal, false);
        if (!member.getMemberId().equals(foundPayment.getPayerMemberId()) || foundPayment.getReservationId() == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "결제 정보를 찾을 수 없습니다.");
        }
        Reservation reservation = reservationRepository.findByReservationId(foundPayment.getReservationId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "예매 주문을 찾을 수 없습니다."));
        if (!member.getMemberId().equals(reservation.getMemberId())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "예매 주문을 찾을 수 없습니다.");
        }
        Payment payment = paymentRepository.findByPaymentId(foundPayment.getPaymentId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "결제 정보를 찾을 수 없습니다."));
        if (!payment.getAmount().equals(request.getAmount())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "결제금액이 일치하지 않습니다.");
        }
        if (payment.getProviderTransactionId() != null && !payment.getProviderTransactionId().equals(request.getPaymentKey())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "결제 식별자가 일치하지 않습니다.");
        }
        if ("APPROVED".equals(payment.getStatus())) return payment;
        if (!"PENDING".equals(payment.getStatus())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "승인할 수 없는 결제입니다.");
        }
        if (payment.getProviderTransactionId() != null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "결제 승인 또는 복구가 진행 중입니다.");
        }
        validateMaintenance();
        validatePayableReservation(reservation);
        List<ReservationItem> items = reservationItemRepository.findByReservationIdOrderBySessionSeatIdAsc(reservation.getReservationId());
        lockAndValidateSeats(reservation, items);
        if (!payment.getAmount().equals(calculatePaymentAmount(items))) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "예매금액과 결제금액이 일치하지 않습니다.");
        }
        if (paymentRepository.findByProviderTransactionId(request.getPaymentKey()).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "이미 사용된 결제 식별자입니다.");
        }
        validatePayableReservation(reservation);
        validateMaintenance();
        // payment.provider_transaction_id 및 updated_at으로 승인 진행 상태를 기록한다.
        payment.setProviderTransactionId(request.getPaymentKey());
        payment.setUpdatedAt(LocalDateTime.now(ZoneOffset.UTC));
        paymentRepository.saveAndFlush(payment);
        return payment;
    }

    // 외부 API 호출에는 서버 확정 금액과 결제별 고정 멱등성 키를 사용한다.
    private TossPaymentResponseDTO callTossConfirmation(Payment payment) {
        return tossRestClient.post().uri("/v1/payments/confirm")
                .header("Idempotency-Key", "CONFIRM-" + payment.getPaymentNo())
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("paymentKey", payment.getProviderTransactionId(), "orderId", payment.getPaymentNo(), "amount", payment.getAmount()))
                .retrieve().body(TossPaymentResponseDTO.class);
    }

    // TX3: 결제, 예매, 예매 상세, 판매 좌석, 승인 이력 및 모바일 티켓 발급을 원자적으로 처리한다.
    private PaymentDTO applyApprovedPayment(Long paymentId, Long reservationId, TossPaymentResponseDTO response) {
        Reservation reservation = reservationRepository.findByReservationId(reservationId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "예매 주문을 찾을 수 없습니다."));
        Payment payment = paymentRepository.findByPaymentId(paymentId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "결제 정보를 찾을 수 없습니다."));
        validateTossApproval(payment, response);
        if ("APPROVED".equals(payment.getStatus())) return toPaymentDTO(payment);
        if (COMPENSATION_PENDING.equals(payment.getFailureCode())) throw new ResponseStatusException(HttpStatus.CONFLICT, "보상 취소 진행 중입니다.");
        if (!"PENDING".equals(payment.getStatus()) || !"PENDING".equals(reservation.getStatus())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "결제 승인 결과를 반영할 수 없는 예매 상태입니다.");
        }
        List<ReservationItem> items = reservationItemRepository.findByReservationIdOrderBySessionSeatIdAsc(reservation.getReservationId());
        List<SessionSeat> seats = lockAndValidateSeats(reservation, items);
        if (!payment.getAmount().equals(calculatePaymentAmount(items))) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "예매금액과 승인금액이 일치하지 않습니다.");
        }
        LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);
        LocalDateTime approvedAt = response.getApprovedAt().withOffsetSameInstant(ZoneOffset.UTC).toLocalDateTime();
        payment.setStatus("APPROVED");
        payment.setApprovedAt(approvedAt);
        payment.setFailureCode(null);
        payment.setUpdatedAt(now);
        reservation.setStatus("CONFIRMED");
        reservation.setConfirmedAt(now);
        reservation.setUpdatedAt(now);
        for (ReservationItem item : items) {
            item.setStatus("VALID");
            item.setUpdatedAt(now);
        }
        for (SessionSeat seat : seats) {
            seat.setStatus("SOLD");
            seat.setUpdatedAt(now);
        }
        paymentRepository.save(payment);
        reservationRepository.save(reservation);
        reservationItemRepository.saveAll(items);
        sessionSeatRepository.saveAll(seats);
        savePaymentHistory(payment, "APPROVED", "PENDING", "APPROVED", null, now);

        // 예매 상세(reservation_item) 1건당 모바일 티켓(ticket) 1건을 발급한다.
        // 기존 TX3에 참여하므로 티켓 발급 실패 시 결제 승인 결과의 내부 DB 반영도 롤백된다.
        ticketService.issueTickets(reservation, items);

        paymentRepository.flush();
        return toPaymentDTO(payment);
    }

    // 결제 요청 시 선택한 수단과 토스페이먼츠의 실제 결제수단을 대조한다.
    // CARD는 일반 카드와 간편결제 통합결제창을 사용하므로 두 응답을 모두 허용한다.
    private boolean matchesMethod(Payment payment, TossPaymentResponseDTO response) {
        String method = response.getMethod();
        return switch (payment.getPaymentMethod()) {
            case "CARD" -> "카드".equals(method) || "간편결제".equals(method);
            case "ACCOUNT_TRANSFER" -> "계좌이체".equals(method);
            case "MOBILE" -> "휴대폰".equals(method);
            case "CULTURE_GIFT_CERTIFICATE" -> "문화상품권".equals(method);
            case "BOOK_GIFT_CERTIFICATE" -> "도서문화상품권".equals(method);
            case "GAME_GIFT_CERTIFICATE" -> "게임문화상품권".equals(method);
            default -> false;
        };
    }

    // 외부 응답의 실제 결제 정보가 payment의 확정 정보와 일치하는지 검증한다.
    private void validateTossApproval(Payment payment, TossPaymentResponseDTO response) {
        if (response == null || !"DONE".equals(response.getStatus())
                || !payment.getPaymentNo().equals(response.getOrderId())
                || payment.getProviderTransactionId() == null
                || !payment.getProviderTransactionId().equals(response.getPaymentKey())
                || !payment.getAmount().equals(response.getTotalAmount())
                || !payment.getAmount().equals(response.getBalanceAmount())
                || !"KRW".equals(response.getCurrency())
                || !matchesMethod(payment, response)
                || response.getApprovedAt() == null ){
            throw new ResponseStatusException(HttpStatus.CONFLICT, "외부 결제 승인 결과를 확인해야 합니다.");
        }
    }

    // member.login_id로 정상 회원을 조회하며 TX1에서는 회원 잠금을 획득한다.
    private Member findPaymentMember(Principal principal, boolean lock) {
        if (principal == null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "로그인이 필요합니다.");
        Member member = (lock ? memberRepository.findMemberByLoginId(principal.getName()) : memberRepository.findByLoginId(principal.getName()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "회원 정보를 찾을 수 없습니다."));
        if (!"ACTIVE".equals(member.getStatus())) throw new ResponseStatusException(HttpStatus.FORBIDDEN, "이용할 수 없는 회원입니다.");
        return member;
    }

    // reservation.status, hold_expires_at 및 공연 회차의 예매 가능 상태를 확인한다.
    private void validatePayableReservation(Reservation reservation) {
        if (!"PENDING".equals(reservation.getStatus())) throw new ResponseStatusException(HttpStatus.CONFLICT, "결제 가능한 예매 주문이 아닙니다.");
        LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);
        if (!reservation.getHoldExpiresAt().isAfter(now)) throw new ResponseStatusException(HttpStatus.CONFLICT, "좌석 선점 시간이 만료되었습니다.");
        PerformanceSession session = performanceService.findNonDraftSession(reservation.getSessionId());
        performanceService.findPublishedPerformance(session.getPerformanceId());
        if (!"OPEN".equals(session.getStatus()) || now.isBefore(session.getBookingOpensAt()) || !session.getBookingClosesAt().isAfter(now)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "현재 결제할 수 없는 공연 회차입니다.");
        }
    }

    // reservation_item 조회 순서대로 session_seat PK를 잠그고 HELD 좌석의 소유 관계를 확인한다.
    private List<SessionSeat> lockAndValidateSeats(Reservation reservation, List<ReservationItem> items) {
        if (items.isEmpty()) throw new ResponseStatusException(HttpStatus.CONFLICT, "예매 상세 정보가 없습니다.");
        List<SessionSeat> lockedSeats = new ArrayList<>();
        for (ReservationItem item : items) {
            if (!"PENDING".equals(item.getStatus())) throw new ResponseStatusException(HttpStatus.CONFLICT, "결제 가능한 예매 상세가 아닙니다.");
            SessionSeat seat = sessionSeatRepository.findBySessionSeatId(item.getSessionSeatId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.CONFLICT, "판매 좌석 정보를 찾을 수 없습니다."));
            if (!reservation.getSessionId().equals(seat.getSessionId()) || !"HELD".equals(seat.getStatus())) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "좌석 선점 상태가 유효하지 않습니다.");
            }
            ReservationItem activeItem = reservationItemRepository.findBySessionSeatIdAndStatusIn(seat.getSessionSeatId(), List.of("PENDING", "VALID"))
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.CONFLICT, "유효한 좌석 선점 정보가 없습니다."));
            if (!reservation.getReservationId().equals(activeItem.getReservationId()) || !item.getReservationItemId().equals(activeItem.getReservationItemId()) || !"PENDING".equals(activeItem.getStatus())) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "좌석 선점 소유 관계가 일치하지 않습니다.");
            }
            lockedSeats.add(seat);
        }
        return lockedSeats;
    }

    // reservation_item의 face_amount - discount_amount + booking_fee_amount를 합산한다.
    private Long calculatePaymentAmount(List<ReservationItem> items) {
        long amount = 0L;
        for (ReservationItem item : items) amount += item.getFaceAmount() - item.getDiscountAmount() + item.getBookingFeeAmount();
        if (amount <= 0 || amount > 999_999_999_999L) throw new ResponseStatusException(HttpStatus.CONFLICT, "결제금액이 유효하지 않습니다.");
        return amount;
    }

    // 점검 시작 시각 포함, 종료 시각 제외. 자정 경계 및 종일 점검을 처리한다.
    private void validateMaintenance() {
        if (!maintenanceEnabled) return;
        LocalTime now = LocalTime.now(ZoneId.of(maintenanceZone));
        LocalTime start = LocalTime.parse(maintenanceStart);
        LocalTime end = LocalTime.parse(maintenanceEnd);
        boolean maintenance;
        if (start.equals(end)) maintenance = true;
        else if (start.isBefore(end)) maintenance = !now.isBefore(start) && now.isBefore(end);
        else maintenance = !now.isBefore(start) || now.isBefore(end);
        if (maintenance) throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "결제 시스템 점검시간입니다.");
    }

    // payment_history에 상태 변경 이력을 추가하며 웹훅 식별자는 NULL로 유지한다.
    private void savePaymentHistory(Payment payment, String eventType, String fromStatus, String toStatus, String resultCode, LocalDateTime now) {
        PaymentHistory history = new PaymentHistory();
        history.setPaymentId(payment.getPaymentId());
        history.setEventType(eventType);
        history.setFromStatus(fromStatus);
        history.setToStatus(toStatus);
        history.setResultCode(resultCode);
        history.setProviderEventRef(null);
        history.setOccurredAt(now);
        paymentHistoryRepository.save(history);
    }

    // 승인 결과가 미확정인 payment만 조회하고 외부 통신은 DB 트랜잭션 밖에서 수행한다.
    @Scheduled(fixedDelayString = "${toss.payments.recovery-interval-ms}")
    public void recoverPendingPayments() {
        LocalDateTime cutoff = LocalDateTime.now(ZoneOffset.UTC).minusSeconds(recoveryWaitSeconds);
        List<Payment> candidates = readTransaction().execute(status -> paymentRepository
                .findByStatusAndProviderTransactionIdIsNotNullAndUpdatedAtLessThanEqualOrderByUpdatedAtAsc("PENDING", cutoff));
        if (candidates == null) return;
        for (Payment candidate : candidates) {
            if (candidate.getReservationId() == null) continue;
            try {
                recoverPayment(candidate);
            } catch (RuntimeException ex) {
                // 외부 응답 본문, 결제키 및 인증정보는 기록하지 않는다.
                LOG.log(System.Logger.Level.WARNING, "결제 복구 재시도 필요: payment_id=" + candidate.getPaymentId());
            }
            if (candidate.getUpdatedAt().isBefore(LocalDateTime.now(ZoneOffset.UTC).minusMinutes(recoveryWarningMinutes))) {
                boolean pending = Boolean.TRUE.equals(readTransaction().execute(status -> paymentRepository.findById(candidate.getPaymentId())
                        .map(p -> "PENDING".equals(p.getStatus())).orElse(false)));
                if (pending) LOG.log(System.Logger.Level.WARNING, "장기 미확정 결제 확인 필요: payment_id=" + candidate.getPaymentId());
            }
        }
    }

    // orderId 기준 조회로 다른 주문의 paymentKey를 잘못 취소하는 일을 방지한다.
    private void recoverPayment(Payment candidate) {
        TossPaymentResponseDTO response = tossRestClient.get().uri("/v1/payments/orders/{orderId}", candidate.getPaymentNo())
                .retrieve().body(TossPaymentResponseDTO.class);
        if (!matchesRecoveryPayment(candidate, response)) return;
        if ("ABORTED".equals(response.getStatus()) || "EXPIRED".equals(response.getStatus())) {
            writeTransaction().executeWithoutResult(status -> finishRecoveredPayment(candidate, "FAILED", "TOSS_" + response.getStatus()));
        } else if ("CANCELED".equals(response.getStatus()) && Long.valueOf(0L).equals(response.getBalanceAmount())) {
            writeTransaction().executeWithoutResult(status -> finishRecoveredPayment(candidate, "CANCELLED", "TOSS_CANCELED"));
        } else if ("DONE".equals(response.getStatus())) {
            validateTossApproval(candidate, response);
            if (!candidate.getAmount().equals(response.getBalanceAmount())) return;
            if (Boolean.TRUE.equals(writeTransaction().execute(status -> prepareCompensation(candidate)))) {
                TossPaymentResponseDTO canceled = tossRestClient.post()
                        .uri("/v1/payments/{paymentKey}/cancel", candidate.getProviderTransactionId())
                        .header("Idempotency-Key", "COMPENSATE-" + candidate.getPaymentNo())
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(Map.of("cancelReason", "예매 승인 결과 반영 불가"))
                        .retrieve().body(TossPaymentResponseDTO.class);
                if (matchesRecoveryPayment(candidate, canceled) && "CANCELED".equals(canceled.getStatus())
                        && Long.valueOf(0L).equals(canceled.getBalanceAmount())) {
                    writeTransaction().executeWithoutResult(status -> finishRecoveredPayment(candidate, "CANCELLED", "TECHNICAL_COMPENSATION"));
                }
            } else {
                writeTransaction().execute(status -> applyApprovedPayment(candidate.getPaymentId(), candidate.getReservationId(), response));
            }
        }
        // READY, IN_PROGRESS, 조회 불가 등은 승인 실패로 단정하지 않는다.
    }

    private boolean matchesRecoveryPayment(Payment payment, TossPaymentResponseDTO response) {
        // 결제 상태와 관계없이 주문번호, 결제키, 최초 결제금액 및 통화는 반드시 일치해야 한다.
        if (response == null || !payment.getPaymentNo().equals(response.getOrderId())
                || payment.getProviderTransactionId() == null || !payment.getProviderTransactionId().equals(response.getPaymentKey())
                || !payment.getAmount().equals(response.getTotalAmount()) || !"KRW".equals(response.getCurrency())) {
            return false;
        }

        // 승인 실패 또는 만료 상태에서는 결제수단이 확정되지 않아 NULL일 수 있다.
        if ("ABORTED".equals(response.getStatus()) || "EXPIRED".equals(response.getStatus())) {
            return response.getMethod() == null || matchesMethod(payment, response);
        }
        return matchesMethod(payment, response);
    }

    // 확정적으로 만료 또는 취소된 예매만 자동 보상 대상으로 삼는다.
    // 일시적인 DB 오류나 좌석 검증 예외는 자동 취소 사유로 사용하지 않는다.
    private boolean prepareCompensation(Payment candidate) {
        Reservation reservation = reservationRepository.findByReservationId(candidate.getReservationId()).orElseThrow();
        Payment payment = paymentRepository.findByPaymentId(candidate.getPaymentId()).orElseThrow();
        if (!"PENDING".equals(payment.getStatus()) || !sameRecoveryIdentity(candidate, payment)) return false;
        if (COMPENSATION_PENDING.equals(payment.getFailureCode())) return true;
        if (!List.of("EXPIRED", "CANCELLED").contains(reservation.getStatus())) return false;
        payment.setFailureCode(COMPENSATION_PENDING);
        payment.setUpdatedAt(LocalDateTime.now(ZoneOffset.UTC));
        paymentRepository.flush();
        return true;
    }

    private boolean sameRecoveryIdentity(Payment candidate, Payment payment) {
        return Objects.equals(candidate.getReservationId(), payment.getReservationId())
                && Objects.equals(candidate.getProviderTransactionId(), payment.getProviderTransactionId())
                && Objects.equals(candidate.getPaymentNo(), payment.getPaymentNo())
                && Objects.equals(candidate.getAmount(), payment.getAmount());
    }

    // 외부에서 실패 또는 전액 취소가 확정된 결제만 종료한다.
    private void finishRecoveredPayment(Payment candidate, String targetStatus, String code) {
        Reservation reservation = reservationRepository.findByReservationId(candidate.getReservationId()).orElseThrow();
        Payment payment = paymentRepository.findByPaymentId(candidate.getPaymentId()).orElseThrow();
        if (!"PENDING".equals(payment.getStatus()) || !sameRecoveryIdentity(candidate, payment)) return;
        LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);
        if ("PENDING".equals(reservation.getStatus()) && !reservation.getHoldExpiresAt().isAfter(now)) {
            List<ReservationItem> items = reservationItemRepository.findByReservationIdOrderBySessionSeatIdAsc(reservation.getReservationId());
            List<SessionSeat> seats = lockAndValidateSeats(reservation, items);
            reservation.setStatus("EXPIRED");
            reservation.setUpdatedAt(now);
            for (ReservationItem item : items) {
                item.setStatus("EXPIRED");
                item.setUpdatedAt(now);
            }
            for (SessionSeat seat : seats) {
                seat.setStatus("AVAILABLE");
                seat.setUpdatedAt(now);
            }
        }
        payment.setStatus(targetStatus);
        payment.setFailureCode(code);
        payment.setApprovedAt(null);
        payment.setUpdatedAt(now);
        savePaymentHistory(payment, targetStatus, "PENDING", targetStatus, code, now);
        paymentRepository.flush();
    }

    // 결제창 실패 통지는 외부 승인 실패의 증거가 아니므로 DB 상태를 변경하지 않는다.
    // orderId가 없는 결제창 종료는 특정 결제와 연결하지 않는다.
    public PaymentDTO notifyPaymentFailure(PaymentFailRequestDTO request, Principal principal) {
        return readTransaction().execute(status -> {
            Member member = findPaymentMember(principal, false);
            if (request.getOrderId() == null || request.getOrderId().isBlank()) return null;
            Payment payment = paymentRepository.findByPaymentNo(request.getOrderId())
                    .filter(p -> member.getMemberId().equals(p.getPayerMemberId()))
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "결제 정보를 찾을 수 없습니다."));
            return toPaymentDTO(payment);
        });
    }

    // payment.payment_id 및 payer_member_id로 본인 결제 결과만 반환한다.
    public PaymentDTO selectPayment(Long paymentId, Principal principal) {
        return readTransaction().execute(status -> toPaymentDTO(findOwnedPayment(paymentId, principal)));
    }

    // reservation.member_id 검증 후 해당 예매의 결제 시도 내역을 최신순으로 반환한다.
    public List<PaymentDTO> selectReservationPayments(Long reservationId, Principal principal) {
        return readTransaction().execute(status -> {
            Member member = findPaymentMember(principal, false);
            reservationRepository.findByReservationIdAndMemberId(reservationId, member.getMemberId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "예매 주문을 찾을 수 없습니다."));
            return paymentRepository.findByReservationIdAndPayerMemberIdOrderByPaymentIdDesc(reservationId, member.getMemberId())
                    .stream().map(this::toPaymentDTO).toList();
        });
    }

    // payment의 소유권 검증 후 payment_history의 처리 이력을 시간순으로 반환한다.
    public List<PaymentHistoryDTO> selectPaymentHistory(Long paymentId, Principal principal) {
        return readTransaction().execute(status -> {
            findOwnedPayment(paymentId, principal);
            return paymentHistoryRepository.findByPaymentIdOrderByOccurredAtAscEventIdAsc(paymentId)
                    .stream().map(this::toPaymentHistoryDTO).toList();
        });
    }

    private Payment findOwnedPayment(Long paymentId, Principal principal) {
        Member member = findPaymentMember(principal, false);
        return paymentRepository.findByPaymentIdAndPayerMemberId(paymentId, member.getMemberId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "결제 정보를 찾을 수 없습니다."));
    }

    // payment_history의 숫자형 식별자는 JSON 문자열로 반환한다.
    private PaymentHistoryDTO toPaymentHistoryDTO(PaymentHistory history) {
        PaymentHistoryDTO dto = new PaymentHistoryDTO();
        dto.setEventId(Objects.toString(history.getEventId(), null));
        dto.setPaymentId(Objects.toString(history.getPaymentId(), null));
        dto.setEventType(history.getEventType());
        dto.setFromStatus(history.getFromStatus());
        dto.setToStatus(history.getToStatus());
        dto.setResultCode(history.getResultCode());
        dto.setOccurredAt(history.getOccurredAt());
        return dto;
    }

    // 식별자 조회와 잠금 트랜잭션을 분리하고 단순 조회는 읽기 전용으로 실행한다.
    private TransactionTemplate readTransaction() {
        TransactionTemplate transaction = writeTransaction();
        transaction.setReadOnly(true);
        return transaction;
    }

    // 각 결제 처리 단계의 독립 트랜잭션을 생성한다.
    private TransactionTemplate writeTransaction() {
        TransactionTemplate transaction = new TransactionTemplate(transactionManager);
        transaction.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
        return transaction;
    }

    // payment의 숫자형 ID는 문자열로 반환하며 외부 결제키는 노출하지 않는다.
    private PaymentDTO toPaymentDTO(Payment payment) {
        PaymentDTO dto = new PaymentDTO();
        dto.setPaymentId(Objects.toString(payment.getPaymentId(), null));
        dto.setPaymentNo(payment.getPaymentNo());
        dto.setReservationId(Objects.toString(payment.getReservationId(), null));
        dto.setTransferOrderId(Objects.toString(payment.getTransferOrderId(), null));
        dto.setPayerMemberId(Objects.toString(payment.getPayerMemberId(), null));
        dto.setPaymentMethod(payment.getPaymentMethod());
        dto.setAmount(payment.getAmount());
        dto.setStatus(payment.getStatus());
        dto.setIdempotencyKey(payment.getIdempotencyKey());
        dto.setFailureCode(payment.getFailureCode());
        dto.setApprovedAt(payment.getApprovedAt());
        dto.setCreatedAt(payment.getCreatedAt());
        dto.setUpdatedAt(payment.getUpdatedAt());
        dto.setOrderId(payment.getPaymentNo());
        dto.setOrderName("StageLink 공연 예매");
        dto.setSuccessUrl(successUrl);
        dto.setFailUrl(failUrl);
        return dto;
    }
}
