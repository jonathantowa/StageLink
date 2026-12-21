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
import com.stagelink.api.payment.dto.TransferPaymentRequestDTO;
import static com.stagelink.api.transfer.service.TransferService.TERMS_VERSION;

import com.stagelink.api.transfer.entity.TransferOrder;
import com.stagelink.api.transfer.entity.TransferListing;
import com.stagelink.api.transfer.entity.TransferStatusHistory;
import com.stagelink.api.transfer.repository.TransferOrderRepository;
import com.stagelink.api.transfer.repository.TransferListingRepository;
import com.stagelink.api.transfer.repository.TransferStatusHistoryRepository;
import com.stagelink.api.ticket.entity.Ticket;
import com.stagelink.api.ticket.repository.TicketRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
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
import java.time.ZonedDateTime;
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

    private final com.stagelink.api.performance.service.DiscountService discounts;

    private final org.springframework.context.ApplicationEventPublisher events;
    private final com.stagelink.api.notification.service.NotificationService notices;
    private final MemberRepository memberRepository;
    private final ReservationRepository reservationRepository;
    private final ReservationItemRepository reservationItemRepository;
    private final SessionSeatRepository sessionSeatRepository;
    private final PaymentRepository paymentRepository;
    private final PaymentHistoryRepository paymentHistoryRepository;
    private final PerformanceService performanceService;
    private final TicketService ticketService;
    private final PlatformTransactionManager transactionManager;
    private final TransferOrderRepository transferOrderRepository;
    private final TransferListingRepository transferListingRepository;
    private final TransferStatusHistoryRepository transferStatusHistoryRepository;
    private final TicketRepository ticketRepository;
    private final EntityManager entityManager;

    @Value("${toss.payments.success-url}")
    private String successUrl;
    @Value("${toss.payments.fail-url}")
    private String failUrl;
    @Value("${transfer.closing-before-start-minutes:60}")
    private long closingBeforeStartMinutes;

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
            if ("PENDING".equals(lockedPayment.getStatus())) {
                var previous = new java.util.HashMap<String, String>();
                for (var item : reservationItemRepository.findByReservationIdOrderBySessionSeatIdAsc(reservationId)) {
                    if (item.getDiscountId() != null)
                        previous.put(item.getReservationItemId().toString(), item.getDiscountId().toString());
                }
                if (!previous.equals(request.getDiscounts() == null ? java.util.Map.of() : request.getDiscounts()))
                    throw new ResponseStatusException(HttpStatus.CONFLICT, "기존 결제 요청의 할인 선택과 다릅니다.");
            }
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
        discounts.apply(reservation, items, request.getDiscounts());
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

    // 양도 결제 TX1: 회원 및 티켓 → 매물 → 주문 → 결제 잠금.
    // 주문에 보존된 금액으로만 결제를 생성하며 무료 양도는 제외한다.
    public PaymentDTO requestTransferPayment(TransferPaymentRequestDTO request, Principal principal) {
        return writeTransaction().execute(status -> {
            Member member = findPaymentMember(principal, true);
            Long orderId = Long.valueOf(request.getTransferOrderId());
            TransferOrder order = lockTransferOrder(orderId);
            if (!member.getMemberId().equals(order.getBuyerId())) throw transferNotFound();
            if (!Boolean.TRUE.equals(request.getPaymentAgreed()) || !TERMS_VERSION.equals(request.getTermsVersion())
                    || request.getConfirmedAmount() == null || request.getConfirmedAmount() != transferAmount(order)) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "양도 약관과 최종 결제금액을 다시 확인해 주세요.");
            }
            if (!List.of("CARD", "ACCOUNT_TRANSFER", "MOBILE", "CULTURE_GIFT_CERTIFICATE",
                    "BOOK_GIFT_CERTIFICATE", "GAME_GIFT_CERTIFICATE").contains(request.getPaymentMethod())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "지원하지 않는 결제수단입니다.");
            }
            Payment existing = paymentRepository.findByPayerMemberIdAndIdempotencyKey(member.getMemberId(), request.getIdempotencyKey()).orElse(null);
            if (existing != null) {
                if (!orderId.equals(existing.getTransferOrderId()) || !request.getPaymentMethod().equals(existing.getPaymentMethod())) {
                    throw new ResponseStatusException(HttpStatus.CONFLICT, "이미 사용된 멱등성 키입니다.");
                }
                // 재요청 시에도 주문의 결제 가능 시간을 확인한다.
                if ("PENDING".equals(existing.getStatus())) validatePayableTransfer(order);
                return toPaymentDTO(paymentRepository.findByPaymentId(existing.getPaymentId()).orElseThrow());
            }
            validateMaintenance();
            validatePayableTransfer(order);
            long amount = transferAmount(order);
            Payment active = paymentRepository.findByTransferOrderIdAndStatusIn(orderId, List.of("PENDING", "APPROVED")).orElse(null);
            LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);
            if (active != null) {
                if (!"PENDING".equals(active.getStatus()) || active.getProviderTransactionId() != null) {
                    throw new ResponseStatusException(HttpStatus.CONFLICT, "결제 승인 또는 복구가 진행 중입니다.");
                }
                active.setStatus("FAILED");
                active.setFailureCode("PAYMENT_REPLACED");
                active.setUpdatedAt(now);
                savePaymentHistory(active, "FAILED", "PENDING", "FAILED", "PAYMENT_REPLACED", now);
                paymentRepository.flush();
            }
            Payment payment = new Payment();
            payment.setPaymentNo("P-" + UUID.randomUUID().toString().replace("-", ""));
            payment.setTransferOrderId(orderId);
            payment.setPayerMemberId(member.getMemberId());
            payment.setPaymentMethod(request.getPaymentMethod());
            payment.setAmount(amount);
            payment.setStatus("PENDING");
            payment.setIdempotencyKey(request.getIdempotencyKey());
            payment.setCreatedAt(now);
            payment.setUpdatedAt(now);
            paymentRepository.save(payment);
            savePaymentHistory(payment, "REQUESTED", null, "PENDING", null, now);
            paymentHistoryRepository.flush();
            return toPaymentDTO(payment);
        });
    }

    // 최초 조회는 잠금 대상 식별용이다. 잠금 후 refresh하여 이전 조회 상태를 재사용하지 않는다.
    private TransferOrder lockTransferOrder(Long orderId) {
        TransferOrder reference = transferOrderRepository.findById(orderId).orElseThrow(this::transferNotFound);
        TransferListing listing = transferListingRepository.findById(reference.getListingId()).orElseThrow(this::transferNotFound);
        Ticket ticket = ticketRepository.findLockedByTicketId(listing.getTicketId()).orElseThrow(this::transferNotFound);
        entityManager.refresh(ticket, LockModeType.PESSIMISTIC_WRITE);
        entityManager.refresh(listing, LockModeType.PESSIMISTIC_WRITE);
        entityManager.refresh(reference, LockModeType.PESSIMISTIC_WRITE);
        return reference;
    }

    private ResponseStatusException transferNotFound() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "양도 주문을 찾을 수 없습니다.");
    }

    // 결제 요청 및 최초 승인 전에 주문과 매물 마감, 티켓 소유권 및 회차를 확인한다.
    private void validatePayableTransfer(TransferOrder order) {
        TransferListing listing = transferListingRepository.findById(order.getListingId()).orElseThrow(this::transferNotFound);
        if (transferListingRepository.existsByTicketIdAndStatusIn(listing.getTicketId(), List.of("CLOSED")))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "이미 양도된 티켓입니다.");
        if (listing.getSellerAgreedAt() == null || order.getBuyerAgreedAt() == null
                || !TERMS_VERSION.equals(listing.getSellerTermsVersion())
                || !TERMS_VERSION.equals(order.getBuyerTermsVersion())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "양도 거래 동의 내역을 확인할 수 없습니다.");
        }
        Ticket ticket = ticketRepository.findById(listing.getTicketId()).orElseThrow(this::transferNotFound);
        LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);
        if (!"PENDING_PAYMENT".equals(order.getStatus()) || !"LOCKED".equals(listing.getStatus())
                || !"LOCKED".equals(ticket.getStatus()) || !listing.getSellerId().equals(ticket.getOwnerMemberId())
                || !order.getExpiresAt().isAfter(now) || !listing.getExpiresAt().isAfter(now)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "결제 가능한 양도 주문이 아닙니다.");
        }
        ReservationItem item = reservationItemRepository.findById(ticket.getReservationItemId()).orElseThrow();
        Reservation reservation = reservationRepository.findById(item.getReservationId()).orElseThrow();
        PerformanceSession session = performanceService.findNonDraftSession(reservation.getSessionId());
        performanceService.findPublishedPerformance(session.getPerformanceId());
        if (!"VALID".equals(item.getStatus()) || !List.of("CONFIRMED", "PARTIALLY_CANCELLED").contains(reservation.getStatus())
                || List.of("CANCELLED", "COMPLETED").contains(session.getStatus())
                || !session.getStartsAt().minusMinutes(closingBeforeStartMinutes).isAfter(now)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "유효하지 않은 양도 대상 티켓입니다.");
        }
    }

    private long transferAmount(TransferOrder order) {
        long amount = order.getSaleAmount() + order.getBuyerFeeAmount() + order.getReissueFeeAmount();
        if (amount <= 0 || amount > 999_999_999_999L) throw new ResponseStatusException(HttpStatus.CONFLICT, "결제금액이 유효하지 않습니다.");
        return amount;
    }

    // TX2: 외부 승인 호출 전에 결제키를 저장한다. 이후 만료 배치는 결과 확정까지 잠금을 복구하지 않는다.
    private Payment prepareTransferConfirmation(PaymentConfirmRequestDTO request, Principal principal, Payment reference) {
        Member member = findPaymentMember(principal, false);
        TransferOrder order = lockTransferOrder(reference.getTransferOrderId());
        Payment payment = paymentRepository.findByPaymentId(reference.getPaymentId()).orElseThrow(this::transferNotFound);
        entityManager.refresh(payment, LockModeType.PESSIMISTIC_WRITE);
        if (!member.getMemberId().equals(order.getBuyerId()) || !member.getMemberId().equals(payment.getPayerMemberId())) throw transferNotFound();
        if (!payment.getAmount().equals(request.getAmount()) || (payment.getProviderTransactionId() != null
                && !payment.getProviderTransactionId().equals(request.getPaymentKey()))) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "결제 정보가 일치하지 않습니다.");
        }
        if ("APPROVED".equals(payment.getStatus())) return payment;
        if (!"PENDING".equals(payment.getStatus()) || payment.getProviderTransactionId() != null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "결제 승인 또는 복구 상태를 확인해주세요.");
        }
        validateMaintenance();
        validatePayableTransfer(order);
        if (payment.getAmount() != transferAmount(order) || paymentRepository.findByProviderTransactionId(request.getPaymentKey()).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "결제금액 또는 결제키가 유효하지 않습니다.");
        }
        payment.setProviderTransactionId(request.getPaymentKey());
        payment.setUpdatedAt(LocalDateTime.now(ZoneOffset.UTC));
        return paymentRepository.saveAndFlush(payment);
    }

    // TX3: 예매 승인과 양도 승인을 구분한다. 양도는 신규 티켓을 발급하지 않는다.
    private PaymentDTO applyApproval(Payment reference, TossPaymentResponseDTO response) {
        if (reference.getTransferOrderId() == null) return applyApprovedPayment(reference.getPaymentId(), reference.getReservationId(), response);
        TransferOrder order = lockTransferOrder(reference.getTransferOrderId());
        Payment payment = paymentRepository.findByPaymentId(reference.getPaymentId()).orElseThrow(this::transferNotFound);
        entityManager.refresh(payment, LockModeType.PESSIMISTIC_WRITE);
        validateTossApproval(payment, response);
        if ("APPROVED".equals(payment.getStatus())) return toPaymentDTO(payment);
        TransferListing listing = transferListingRepository.findById(order.getListingId()).orElseThrow();
        Ticket ticket = ticketRepository.findById(listing.getTicketId()).orElseThrow();
        // 승인 진행 중 마감 시각이 지나도 외부에서 확정된 승인은 반영한다.
        // 거래 상태가 손상된 경우 임의 복구하지 않고 PENDING으로 남겨 재확인한다.
        if (!"PENDING".equals(payment.getStatus()) || !"PENDING_PAYMENT".equals(order.getStatus())
                || !"LOCKED".equals(listing.getStatus()) || !"LOCKED".equals(ticket.getStatus())
                || !listing.getSellerId().equals(ticket.getOwnerMemberId()) || !order.getBuyerId().equals(payment.getPayerMemberId())
                || payment.getAmount() != transferAmount(order)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "양도 승인 결과를 반영할 수 없습니다.");
        }
        LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);
        payment.setStatus("APPROVED");
        payment.setApprovedAt(response.getApprovedAt().withOffsetSameInstant(ZoneOffset.UTC).toLocalDateTime());
        payment.setFailureCode(null);
        payment.setUpdatedAt(now);
        order.setStatus("PAID");
        events.publishEvent(new com.stagelink.api.transfer.service.TransferService.PaidOrder(order.getTransferOrderId()));
        order.setUpdatedAt(now);
        savePaymentHistory(payment, "APPROVED", "PENDING", "APPROVED", null, now);
        TransferStatusHistory history = new TransferStatusHistory();
        history.setTransferOrderId(order.getTransferOrderId());
        history.setFromStatus("PENDING_PAYMENT");
        history.setToStatus("PAID");
        history.setReasonCode("PAYMENT_APPROVED");
        history.setActorId(order.getBuyerId());
        history.setOccurredAt(now);
        transferStatusHistoryRepository.save(history);
        paymentRepository.flush();
        return toPaymentDTO(payment);
    }

    // 외부 실패 또는 전액 취소가 확정된 경우에만 결제를 종료한다.
    // 주문과 매물의 만료/재판매 처리는 TransferService의 후속 만료 배치에서 담당한다.
    private void finishTransferFailure(Payment candidate, String target, String code) {
        lockTransferOrder(candidate.getTransferOrderId());
        Payment payment = paymentRepository.findByPaymentId(candidate.getPaymentId()).orElseThrow();
        entityManager.refresh(payment, LockModeType.PESSIMISTIC_WRITE);
        if (!"PENDING".equals(payment.getStatus()) || !sameRecoveryIdentity(candidate, payment)
                || !Objects.equals(candidate.getTransferOrderId(), payment.getTransferOrderId())) return;
        LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);
        payment.setStatus(target);
        payment.setFailureCode(code);
        payment.setApprovedAt(null);
        payment.setUpdatedAt(now);
        savePaymentHistory(payment, target, "PENDING", target, code, now);
        paymentRepository.flush();
    }

    // 구매자 본인의 양도 결제 시도 내역을 최신순으로 조회한다.
    public List<PaymentDTO> selectTransferPayments(Long orderId, Principal principal) {
        return readTransaction().execute(status -> {
            Member member = findPaymentMember(principal, false);
            TransferOrder order = transferOrderRepository.findById(orderId).orElseThrow(this::transferNotFound);
            if (!member.getMemberId().equals(order.getBuyerId())) throw transferNotFound();
            return paymentRepository.findByTransferOrderIdAndPayerMemberIdOrderByPaymentIdDesc(orderId, member.getMemberId())
                    .stream().map(this::toPaymentDTO).toList();
        });
    }

    // TX2 커밋 후 외부 승인 API를 호출하고 TX3에서 승인 결과를 반영한다.
    public PaymentDTO confirmPayment(PaymentConfirmRequestDTO request, Principal principal) {
        Payment reference = readTransaction().execute(status -> paymentRepository.findByPaymentNo(request.getOrderId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "결제 정보를 찾을 수 없습니다.")));
        Payment payment = writeTransaction().execute(status -> reference.getTransferOrderId() == null ? preparePaymentConfirmation(request, principal, reference) : prepareTransferConfirmation(request, principal, reference));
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
        return writeTransaction().execute(status -> applyApproval(payment, response));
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
        savePaymentHistory(payment, "APPROVED", "PENDING", "APPROVED", null, now);
        confirmTickets(reservation, items, seats, now);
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

    public record Maintenance(boolean active, String start, String end, long refreshAfterMillis) {}

    // 화면과 결제 요청에서 같은 서버 시각을 기준으로 점검 여부를 판단한다.
    public Maintenance maintenance() {
        if (!maintenanceEnabled) return new Maintenance(false, maintenanceStart, maintenanceEnd, 0);
        ZonedDateTime current = ZonedDateTime.now(ZoneId.of(maintenanceZone));
        LocalTime now = current.toLocalTime();
        LocalTime start = LocalTime.parse(maintenanceStart);
        LocalTime end = LocalTime.parse(maintenanceEnd);
        boolean maintenance = isMaintenanceTime(now, start, end);
        ZonedDateTime next = current.with(maintenance ? end : start);
        if (!next.isAfter(current)) next = next.plusDays(1);
        return new Maintenance(maintenance, maintenanceStart, maintenanceEnd,
                Duration.between(current, next).toMillis() + 1);
    }

    // 시작 시각은 포함하고 종료 시각은 제외한다. 시작과 종료가 같으면 종일 점검이다.
    static boolean isMaintenanceTime(LocalTime now, LocalTime start, LocalTime end) {
        if (start.isBefore(end)) return !now.isBefore(start) && now.isBefore(end);
        return !now.isBefore(start) || now.isBefore(end);
    }

    private void validateMaintenance() {
        if (maintenance().active())
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "결제 시스템 점검시간입니다.");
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
            if (candidate.getReservationId() == null && candidate.getTransferOrderId() == null) continue;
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
        if (!matchesRecoveryPayment(candidate, response)) {
            // 조회 불일치는 확정 실패가 아니다. 결제키나 외부 응답은 로그에 남기지 않는다.
            LOG.log(System.Logger.Level.WARNING, "결제 복구 응답 불일치: payment_id=" + candidate.getPaymentId());
            return;
        }
        if (candidate.getTransferOrderId() != null) {
            // 미확정 상태는 그대로 유지한다. 확정 실패 및 전액 취소만 종료한다.
            if ("ABORTED".equals(response.getStatus()) || "EXPIRED".equals(response.getStatus())) {
                writeTransaction().executeWithoutResult(status -> finishTransferFailure(candidate, "FAILED", "TOSS_" + response.getStatus()));
            } else if ("CANCELED".equals(response.getStatus()) && Long.valueOf(0L).equals(response.getBalanceAmount())) {
                writeTransaction().executeWithoutResult(status -> finishTransferFailure(candidate, "CANCELLED", "TOSS_CANCELED"));
            } else if ("DONE".equals(response.getStatus())) {
                writeTransaction().execute(status -> applyApproval(candidate, response));
            } else {
                LOG.log(System.Logger.Level.WARNING, "양도 결제 결과 미확정: payment_id=" + candidate.getPaymentId());
            }
            return;
        }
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
        if ("ABORTED".equals(response.getStatus()) || "EXPIRED".equals(response.getStatus())
                || ("CANCELED".equals(response.getStatus()) && Long.valueOf(0L).equals(response.getBalanceAmount()))) {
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
                && Objects.equals(candidate.getTransferOrderId(), payment.getTransferOrderId())
                && Objects.equals(candidate.getPayerMemberId(), payment.getPayerMemberId())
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
        dto.setOrderName(payment.getTransferOrderId() == null ? "StageLink 공연 예매" : "StageLink 공식 티켓 양도");
        dto.setSuccessUrl(successUrl);
        dto.setFailUrl(failUrl);
        return dto;
    }

    // 무료 예매는 결제 행을 생성하지 않는다. 금액과 소유권은 DB에서 다시 확인한다.
    public void confirmFree(Long id, Principal principal) {
        writeTransaction().executeWithoutResult(status -> {
            Reservation reservation = lockOwned(id, principal);
            List<ReservationItem> items = reservationItemRepository.findByReservationIdOrderBySessionSeatIdAsc(id);
            if (items.isEmpty() || items.stream().anyMatch(item ->
                    item.getFaceAmount() - item.getDiscountAmount() + item.getBookingFeeAmount() != 0)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "무료 예매 대상이 아닙니다.");
            }
            if ("CONFIRMED".equals(reservation.getStatus())) return;
            validatePayableReservation(reservation);
            if (paymentRepository.findByReservationIdAndStatusIn(id, List.of("PENDING", "APPROVED")).isPresent())
                throw new ResponseStatusException(HttpStatus.CONFLICT, "진행 중인 결제를 확인해 주세요.");
            List<SessionSeat> seats = lockAndValidateSeats(reservation, items);
            confirmTickets(reservation, items, seats, LocalDateTime.now(ZoneOffset.UTC));
        });
    }

    private Reservation lockOwned(Long id, Principal principal) {
        Member member = findPaymentMember(principal, true);
        return reservationRepository.findByReservationId(id)
                .filter(r -> r.getMemberId().equals(member.getMemberId()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "예매 주문을 찾을 수 없습니다."));
    }

    // 승인 요청이 시작된 결제는 좌석을 임의로 풀지 않는다.
    public void releaseHold(Long id, Principal principal) {
        writeTransaction().executeWithoutResult(status -> {
            Reservation reservation = lockOwned(id, principal);
            if ("CANCELLED".equals(reservation.getStatus())) return;
            if (!"PENDING".equals(reservation.getStatus()))
                throw new ResponseStatusException(HttpStatus.CONFLICT, "선점 중인 예매만 해제할 수 있습니다.");
            Payment payment = paymentRepository.findByReservationIdAndStatusIn(id, List.of("PENDING", "APPROVED")).orElse(null);
            LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);
            if (payment != null) {
                if (!"PENDING".equals(payment.getStatus()) || payment.getProviderTransactionId() != null)
                    throw new ResponseStatusException(HttpStatus.CONFLICT, "승인 결과 확인 중에는 해제할 수 없습니다.");
                payment.setStatus("FAILED");
                payment.setFailureCode("HOLD_RELEASED");
                payment.setUpdatedAt(now);
                savePaymentHistory(payment, "FAILED", "PENDING", "FAILED", "HOLD_RELEASED", now);
            }
            List<ReservationItem> items = reservationItemRepository.findByReservationIdOrderBySessionSeatIdAsc(id);
            List<SessionSeat> seats = lockAndValidateSeats(reservation, items);
            reservation.setStatus("CANCELLED");
            reservation.setUpdatedAt(now);
            items.forEach(item -> {
                item.setStatus("CANCELLED");
                item.setUpdatedAt(now);
            });
            seats.forEach(seat -> {
                seat.setStatus("AVAILABLE");
                seat.setUpdatedAt(now);
            });
        });
    }

    private void confirmTickets(Reservation reservation, List<ReservationItem> items,
                                List<SessionSeat> seats, LocalDateTime now) {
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

        reservationRepository.save(reservation);
        reservationItemRepository.saveAll(items);
        sessionSeatRepository.saveAll(seats);


        // 예매 상세(reservation_item) 1건당 모바일 티켓(ticket) 1건을 발급한다.
        // 기존 TX3에 참여하므로 티켓 발급 실패 시 결제 승인 결과의 내부 DB 반영도 롤백된다.
        ticketService.issueTickets(reservation, items);
        notices.create(reservation.getMemberId(), "TICKET", "예매 및 티켓 발급 완료",
                "예매 " + reservation.getReservationId() + " · 모바일 티켓 " + items.size() + "매를 발급했습니다.");
    }
}
