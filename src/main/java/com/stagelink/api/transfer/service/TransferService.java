package com.stagelink.api.transfer.service;

import com.stagelink.api.transfer.dto.*;
import com.stagelink.api.payment.service.SettlementAccountService;
import com.stagelink.api.payment.service.SettlementService;
import com.stagelink.api.notification.service.NotificationService;
import com.stagelink.api.ticket.service.TicketAccessCodeService;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.transaction.event.TransactionalEventListener;
import com.stagelink.api.transfer.entity.*;
import com.stagelink.api.transfer.repository.*;
import com.stagelink.api.cancellation.service.CancellationService;
import com.stagelink.api.member.entity.Member;
import com.stagelink.api.member.repository.MemberRepository;
import com.stagelink.api.ticket.entity.Ticket;
import com.stagelink.api.ticket.repository.TicketRepository;
import com.stagelink.api.reservation.entity.*;
import com.stagelink.api.reservation.repository.*;
import com.stagelink.api.performance.entity.*;
import com.stagelink.api.performance.repository.*;
import com.stagelink.api.payment.entity.Payment;
import com.stagelink.api.payment.entity.PaymentHistory;
import com.stagelink.api.payment.repository.PaymentRepository;
import com.stagelink.api.payment.repository.PaymentHistoryRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.server.ResponseStatusException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.*;
import java.util.*;

// 공식 양도 등록, 조회, 철회 및 만료를 담당한다.
// 쓰기 업무의 잠금 순서: ticket -> transfer_listing -> transfer_order.
// 잠금 조회 후 refresh로 영속성 컨텍스트의 이전 상태를 갱신한다.
// 결제 연동은 22회차, 소유권 이전은 23회차에서 처리한다.
@Service
@RequiredArgsConstructor
public class TransferService {

    private final com.stagelink.api.performance.service.DiscountService discounts;

    private final SettlementAccountService settlementAccounts;
    private final SettlementService settlements;
    private final TicketAccessCodeService codes;
    private final TicketTransferHistoryRepository transfers;
    private final NotificationService notices;
    private final ApplicationEventPublisher events;

    public record PaidOrder(Long id) {}

    public static final String TERMS_VERSION = "1.2";

    private void requireConsent(Boolean agreed, java.util.Set<String> items, String version) {
        if (!Boolean.TRUE.equals(agreed) || !TERMS_VERSION.equals(version)
                || !java.util.Set.of("TERMS", "RIGHTS", "REFUND", "SCHEDULE").equals(items))
            throw error(HttpStatus.BAD_REQUEST, "양도 조건을 다시 확인하고 동의해 주세요.");
    }
    private final TransferPolicyRepository transferPolicyRepository;
    private final TransferListingRepository transferListingRepository;
    private final TransferOrderRepository transferOrderRepository;
    private final TransferStatusHistoryRepository transferStatusHistoryRepository;
    private final TicketRepository ticketRepository;
    private final MemberRepository memberRepository;
    private final com.stagelink.api.member.service.RestrictionService restrictions;
    private final ReservationItemRepository reservationItemRepository;
    private final ReservationRepository reservationRepository;
    private final PerformanceSessionRepository performanceSessionRepository;
    private final PerformanceRepository performanceRepository;
    private final CategoryRepository categoryRepository;
    private final VenueRepository venueRepository;
    private final SessionSeatRepository sessionSeatRepository;
    private final SeatRepository seatRepository;
    private final SeatGradeRepository seatGradeRepository;
    private final CancellationService cancellationService;
    private final TransferMailService transferMailService;
    private final PlatformTransactionManager transactionManager;
    private final EntityManager entityManager;
    private final PaymentRepository paymentRepository;
    private final PaymentHistoryRepository paymentHistoryRepository;
    private static final List<String> ACTIVE_LISTINGS = List.of("OPEN", "LOCKED");
    private static final List<String> ACTIVE_ORDERS = List.of("PENDING_ACCEPTANCE", "PENDING_PAYMENT", "PAID", "COMPLETED");
    @Value("${transfer.closing-before-start-minutes:60}")
    private long closingBeforeStartMinutes;

    // 구매 주문 결제 가능 시간(분). 매물 마감 시각을 초과하지 않는다.
    @Value("${transfer.payment-expiration-minutes:10}")
    private long paymentExpirationMinutes;

    // 사전 조회: 소유권 확인 후 정책, 취득금액, 환불 예상액을 조회한다.
    @Transactional(readOnly = true)
    public TransferPreviewDTO preview(String loginId, Long ticketId) {
        Member member = member(loginId);
        Ticket ticket = ticketRepository.findByTicketIdAndOwnerMemberId(ticketId, member.getMemberId())
                .orElseThrow(() -> error(HttpStatus.NOT_FOUND, "티켓을 찾을 수 없습니다."));
        return buildPreview(ticket, Instant.now());
    }

    // 등록: 티켓 잠금 후 모든 조건을 재검증한다. 매물, 지정 주문, 이력,
    // 티켓 LOCKED 변경을 동일 트랜잭션으로 처리하여 부분 저장을 방지한다.
    @Transactional
    public TransferListingDTO register(String loginId, TransferListingRequestDTO request) {
        Member seller = transferMember(loginId);
        requireConsent(request.getAgreed(), request.getAgreedItems(), request.getTermsVersion());
        settlementAccounts.requireVerified(seller.getMemberId());
        Ticket ticket = ticketRepository.findLockedByTicketId(Long.valueOf(request.getTicketId())).orElseThrow(() -> error(HttpStatus.NOT_FOUND, "티켓을 찾을 수 없습니다."));
        entityManager.refresh(ticket, LockModeType.PESSIMISTIC_WRITE);
        if (!seller.getMemberId().equals(ticket.getOwnerMemberId()))
            throw error(HttpStatus.FORBIDDEN, "본인 티켓만 양도할 수 있습니다.");
        Instant now = Instant.now();
        TransferPreviewDTO preview = buildPreview(ticket, now);
        if (!Boolean.TRUE.equals(preview.getTransferable()))
            throw error(HttpStatus.CONFLICT, preview.getUnavailableReason());
        TransferPolicyDTO policy = preview.getTransferPolicy();
        long price = request.getAskingPrice();
        if (price < 0 || price > preview.getPriceCapAmount())
            throw error(HttpStatus.BAD_REQUEST, "양도 가격 상한을 초과했습니다.");
        if (!(price == 0 ? "Y".equals(policy.getAllowFree()) : "Y".equals(policy.getAllowPaid())))
            throw error(HttpStatus.CONFLICT, "허용되지 않는 양도 가격입니다.");
        if (!request.getExpiresAt().isAfter(now) || request.getExpiresAt().isAfter(preview.getLatestExpiresAt()))
            throw error(HttpStatus.BAD_REQUEST, "양도 마감 시각이 허용 범위를 벗어났습니다.");
        Long buyerId = null;
        if ("DESIGNATED".equals(request.getMatchingType())) {
            // 지정 양도는 현재 소유자의 취득 금액으로만 등록한다. 구매 수수료는 포함하지 않는다.
            if (price != preview.getAcquisitionAmount())
                throw error(HttpStatus.BAD_REQUEST, "지정 양도는 실구매가로만 등록할 수 있습니다.");
            if (!"Y".equals(policy.getAllowDesignated()) || request.getDesignatedLoginId() == null)
                throw error(HttpStatus.BAD_REQUEST, "지정 양도 대상 또는 정책을 확인해 주세요.");
            buyerId = memberRepository.findByLoginIdAndStatus(request.getDesignatedLoginId(), "ACTIVE")
                    .orElseThrow(() -> error(HttpStatus.BAD_REQUEST, "지정 회원을 찾을 수 없습니다.")).getMemberId();
            if (buyerId.equals(seller.getMemberId())) throw error(HttpStatus.BAD_REQUEST, "본인을 지정할 수 없습니다.");
        } else if (!"PUBLIC".equals(request.getMatchingType()) || request.getDesignatedLoginId() != null) {
            throw error(HttpStatus.BAD_REQUEST, "양도 유형을 확인해 주세요.");
        }
        LocalDateTime time = utc(now);
        TransferListing listing = new TransferListing();
        listing.setTicketId(ticket.getTicketId()); listing.setSellerId(seller.getMemberId());
        listing.setPolicyId(Long.valueOf(policy.getPolicyId())); listing.setMatchingType(request.getMatchingType());
        listing.setDesignatedMemberId(buyerId); listing.setPriceCapAmount(preview.getPriceCapAmount());
        listing.setAskingPrice(price); listing.setStatus("OPEN"); listing.setExpiresAt(utc(request.getExpiresAt()));
        listing.setSellerAgreedAt(time);
        listing.setSellerTermsVersion(request.getTermsVersion());
        listing.setCreatedAt(time); listing.setUpdatedAt(time);
        listing = transferListingRepository.save(listing);
        history(listing.getListingId(), null, null, "OPEN", "REGISTERED", seller.getMemberId(), time);
        ticket.setStatus("LOCKED"); ticket.setUpdatedAt(time);
        TransferOrder order = null;
        if (buyerId != null) {
            order = new TransferOrder();
            order.setOrderNo(UUID.randomUUID().toString()); order.setListingId(listing.getListingId()); order.setBuyerId(buyerId);
            order.setSaleAmount(price); order.setBuyerFeeAmount(fee(price, policy.getBuyerFeeRatePct()));
            order.setSellerFeeAmount(0L); order.setReissueFeeAmount(0L); order.setStatus("PENDING_ACCEPTANCE");
            order.setExpiresAt(listing.getExpiresAt()); order.setCreatedAt(time); order.setUpdatedAt(time);
            order.setIdempotencyKey(UUID.randomUUID().toString());
            order = transferOrderRepository.save(order);
            history(null, order.getTransferOrderId(), null, "PENDING_ACCEPTANCE", "DESIGNATED_INVITATION", seller.getMemberId(), time);
            notices.create(buyerId, "TRANSFER", "지정 양도 요청이 도착했습니다",
                    "주문 " + order.getTransferOrderId() + " · 지정 양도에서 티켓과 금액을 확인한 뒤 수락하거나 거절해 주세요.");
        }
        TransferListingDTO result = listingDTO(listing, false);
        if (order != null) result.setTransferOrderId(id(order.getTransferOrderId()));
        return result;
    }

    // 공개 조회에서는 판매자 및 티켓 내부 식별자를 숨긴다.
    @Transactional(readOnly = true)
    public List<TransferListingDTO> publicListings() {
        return transferListingRepository.findByMatchingTypeAndStatusAndExpiresAtAfterOrderByCreatedAtDescListingIdDesc(
                "PUBLIC", "OPEN", utc(Instant.now())).stream().map(l -> listingDTO(l, true)).toList();
    }
    @Transactional(readOnly = true)
    public List<TransferListingDTO> myListings(String loginId) {
        return transferListingRepository.findBySellerIdOrderByCreatedAtDescListingIdDesc(member(loginId).getMemberId())
                .stream().map(l -> listingDTO(l, false)).toList();
    }
    @Transactional(readOnly = true)
    public List<TransferListingDTO> designatedListings(String loginId) {
        return transferListingRepository.findByDesignatedMemberIdAndMatchingTypeOrderByCreatedAtDescListingIdDesc(
                member(loginId).getMemberId(), "DESIGNATED").stream().map(l -> listingDTO(l, false)).toList();
    }

    // 매물 상세: 공개 판매 중 매물 또는 거래 당사자에게만 제공한다.
    @Transactional(readOnly = true)
    public TransferListingDTO detail(String loginId, Long listingId) {
        TransferListing listing = transferListingRepository.findById(listingId)
                .orElseThrow(() -> error(HttpStatus.NOT_FOUND, "양도 매물을 찾을 수 없습니다."));
        Long memberId = loginId == null ? null : member(loginId).getMemberId();
        if (memberId != null && (memberId.equals(listing.getSellerId()) || memberId.equals(listing.getDesignatedMemberId())))
            return listingDTO(listing, false);
        if (!"PUBLIC".equals(listing.getMatchingType()) || !"OPEN".equals(listing.getStatus())
                || !listing.getExpiresAt().isAfter(utc(Instant.now())))
            throw error(HttpStatus.NOT_FOUND, "양도 매물을 찾을 수 없습니다.");
        return listingDTO(listing, true);
    }

    // 공개 구매: 티켓 → 매물 → 주문 순서로 잠그고 중복 구매를 방지한다.
    @Transactional
    public TransferOrderDTO purchase(String loginId, TransferPurchaseRequestDTO request) {
        Long buyerId = transferMember(loginId).getMemberId();
        Long listingId = Long.valueOf(request.getListingId());
        TransferListing initial = transferListingRepository.findById(listingId)
                .orElseThrow(() -> error(HttpStatus.NOT_FOUND, "양도 매물을 찾을 수 없습니다."));
        Ticket ticket = ticketRepository.findLockedByTicketId(initial.getTicketId()).orElseThrow();
        entityManager.refresh(ticket, LockModeType.PESSIMISTIC_WRITE);
        TransferListing listing = transferListingRepository.findLockedByListingId(listingId).orElseThrow();
        entityManager.refresh(listing, LockModeType.PESSIMISTIC_WRITE);
        TransferOrder existing = transferOrderRepository.findByBuyerIdAndIdempotencyKey(buyerId, request.getIdempotencyKey()).orElse(null);
        if (existing != null) {
            if (!listingId.equals(existing.getListingId())) throw error(HttpStatus.CONFLICT, "이미 사용된 구매 요청 식별자입니다.");
            return orderDTO(existing);
        }
        if (!"PUBLIC".equals(listing.getMatchingType())) throw error(HttpStatus.CONFLICT, "공개 양도 매물만 구매할 수 있습니다.");
        if (buyerId.equals(listing.getSellerId())) throw error(HttpStatus.BAD_REQUEST, "본인 매물은 구매할 수 없습니다.");
        LocalDateTime now = utc(Instant.now());
        validatePurchasable(ticket, listing, now);
        if (transferOrderRepository.findLockedByListingIdAndStatusIn(listingId, ACTIVE_ORDERS).isPresent())
            throw error(HttpStatus.CONFLICT, "이미 구매가 진행 중입니다.");
        TransferPolicy policy = transferPolicyRepository.findById(listing.getPolicyId()).orElseThrow();
        long saleAmount = listing.getAskingPrice();
        long buyerFeeAmount = fee(saleAmount, policy.getBuyerFeeRatePct());
        TransferOrder order = new TransferOrder();
        order.setOrderNo(UUID.randomUUID().toString());
        order.setListingId(listingId); order.setBuyerId(buyerId);
        order.setSaleAmount(saleAmount); order.setBuyerFeeAmount(buyerFeeAmount);
        order.setSellerFeeAmount(0L); order.setReissueFeeAmount(0L);
        order.setExpiresAt(calculatePaymentDeadline(listing, now));
        order.setCreatedAt(now); order.setUpdatedAt(now);
        requirePurchaseConsent(listing, request.getAgreed(), request.getAgreedItems(), request.getTermsVersion());
        order.setBuyerAgreedAt(now);
        order.setBuyerTermsVersion(request.getTermsVersion());
        order.setIdempotencyKey(request.getIdempotencyKey());
        String next = saleAmount + buyerFeeAmount == 0L ? "PAID" : "PENDING_PAYMENT";
        order.setStatus(next); order = transferOrderRepository.save(order);
        listing.setStatus("LOCKED"); listing.setUpdatedAt(now);
        history(listingId, null, "OPEN", "LOCKED", "PURCHASE_REQUESTED", buyerId, now);
        history(null, order.getTransferOrderId(), null, next, "PURCHASE_REQUESTED", buyerId, now);
        if ("PAID".equals(next)) events.publishEvent(new PaidOrder(order.getTransferOrderId()));
        return orderDTO(order);
    }

    // 지정 양도: 기존 주문만 수락/거절하며 상태 변경과 이력을 함께 저장한다.
    @Transactional
    public TransferOrderDTO decide(String loginId, Long transferOrderId, TransferDecisionRequestDTO request) {
        Long buyerId = ("ACCEPT".equals(request.getDecision()) ? transferMember(loginId) : member(loginId)).getMemberId();
        TransferOrder initialOrder = transferOrderRepository.findById(transferOrderId)
                .orElseThrow(() -> error(HttpStatus.NOT_FOUND, "양도 주문을 찾을 수 없습니다."));
        TransferListing initial = transferListingRepository.findById(initialOrder.getListingId()).orElseThrow();
        Ticket ticket = ticketRepository.findLockedByTicketId(initial.getTicketId()).orElseThrow();
        entityManager.refresh(ticket, LockModeType.PESSIMISTIC_WRITE);
        TransferListing listing = transferListingRepository.findLockedByListingId(initial.getListingId()).orElseThrow();
        entityManager.refresh(listing, LockModeType.PESSIMISTIC_WRITE);
        TransferOrder order = transferOrderRepository.findLockedByTransferOrderId(transferOrderId).orElseThrow();
        entityManager.refresh(order, LockModeType.PESSIMISTIC_WRITE);
        if (!listing.getListingId().equals(order.getListingId())
                || !ticket.getTicketId().equals(listing.getTicketId())
                || !"DESIGNATED".equals(listing.getMatchingType()) || !buyerId.equals(order.getBuyerId())
                || !buyerId.equals(listing.getDesignatedMemberId()))
            throw error(HttpStatus.NOT_FOUND, "양도 주문을 찾을 수 없습니다.");
        String decision = request.getDecision();
        if (!List.of("ACCEPT", "DECLINE").contains(decision)) throw error(HttpStatus.BAD_REQUEST, "올바르지 않은 양도 응답입니다.");
        if ("ACCEPT".equals(decision) && List.of("PENDING_PAYMENT", "PAID", "COMPLETED").contains(order.getStatus())) return orderDTO(order);
        if ("DECLINE".equals(decision) && "DECLINED".equals(order.getStatus())) return orderDTO(order);
        if (!"PENDING_ACCEPTANCE".equals(order.getStatus())) throw error(HttpStatus.CONFLICT, "이미 처리된 지정 양도 주문입니다.");
        LocalDateTime now = utc(Instant.now());
        validatePurchasable(ticket, listing, now);
        if (!order.getExpiresAt().isAfter(now)) throw error(HttpStatus.CONFLICT, "지정 양도 수락 시간이 만료되었습니다.");
        if ("DECLINE".equals(decision)) {
            order.setStatus("DECLINED"); order.setUpdatedAt(now);
            listing.setStatus("CANCELLED"); listing.setUpdatedAt(now);
            ticket.setStatus("ACTIVE"); ticket.setUpdatedAt(now);
            history(null, transferOrderId, "PENDING_ACCEPTANCE", "DECLINED", "DESIGNATED_DECLINED", buyerId, now);
            history(listing.getListingId(), null, "OPEN", "CANCELLED", "DESIGNATED_DECLINED", buyerId, now);
            notices.create(listing.getSellerId(), "TRANSFER", "지정 양도 요청이 거절되었습니다",
                    "주문 " + transferOrderId + " · 티켓은 회원님께 그대로 남아 있습니다. 양도 가능 기간에 다시 등록할 수 있습니다.");
            return orderDTO(order);
        }
        requirePurchaseConsent(listing, request.getAgreed(), request.getAgreedItems(), request.getTermsVersion());
        order.setBuyerAgreedAt(now);
        order.setBuyerTermsVersion(request.getTermsVersion());
        long total = order.getSaleAmount() + order.getBuyerFeeAmount() + order.getReissueFeeAmount();
        String next = total == 0L ? "PAID" : "PENDING_PAYMENT";
        order.setStatus(next); order.setAcceptedAt(now); order.setUpdatedAt(now);
        order.setExpiresAt(calculatePaymentDeadline(listing, now));
        listing.setStatus("LOCKED"); listing.setUpdatedAt(now);
        history(null, transferOrderId, "PENDING_ACCEPTANCE", next, "DESIGNATED_ACCEPTED", buyerId, now);
        if ("PAID".equals(next)) events.publishEvent(new PaidOrder(order.getTransferOrderId()));
        history(listing.getListingId(), null, "OPEN", "LOCKED", "DESIGNATED_ACCEPTED", buyerId, now);
        return orderDTO(order);
    }

    // 주문 상세: 판매자 및 구매자만 접근할 수 있다.
    @Transactional(readOnly = true)
    public TransferOrderDTO orderDetail(String loginId, Long transferOrderId) {
        Long memberId = member(loginId).getMemberId();
        TransferOrder order = transferOrderRepository.findById(transferOrderId)
                .orElseThrow(() -> error(HttpStatus.NOT_FOUND, "양도 주문을 찾을 수 없습니다."));
        TransferListing listing = transferListingRepository.findById(order.getListingId()).orElseThrow();
        if (!memberId.equals(order.getBuyerId()) && !memberId.equals(listing.getSellerId()))
            throw error(HttpStatus.NOT_FOUND, "양도 주문을 찾을 수 없습니다.");
        return orderDTO(order);
    }

    // 구매자별 주문 목록을 생성 시각 내림차순으로 조회한다.
    @Transactional(readOnly = true)
    public List<TransferOrderDTO> myOrders(String loginId) {
        return transferOrderRepository.findByBuyerIdOrderByCreatedAtDescTransferOrderIdDesc(member(loginId).getMemberId())
                .stream().map(this::orderDTO).toList();
    }

    // 잠금 이후 티켓, 매물, 원예매 및 회차 상태를 재검증한다.
    private void requirePurchaseConsent(TransferListing listing, Boolean agreed, java.util.Set<String> items, String version) {
        requireConsent(agreed, items, version);
        if (listing.getSellerAgreedAt() == null || !TERMS_VERSION.equals(listing.getSellerTermsVersion()))
            throw error(HttpStatus.CONFLICT, "판매자의 최신 양도 약관 동의가 필요합니다.");
    }

    private void validatePurchasable(Ticket ticket, TransferListing listing, LocalDateTime now) {
        // 거래가 완료된 티켓은 기존에 등록된 매물로도 재양도할 수 없다.
        if (transferListingRepository.existsByTicketIdAndStatusIn(ticket.getTicketId(), List.of("CLOSED")))
            throw error(HttpStatus.CONFLICT, "양도받은 티켓은 다시 양도할 수 없습니다.");
        if (!"OPEN".equals(listing.getStatus()) || !listing.getExpiresAt().isAfter(now))
            throw error(HttpStatus.CONFLICT, "현재 구매할 수 없는 양도 매물입니다.");
        if (!ticket.getTicketId().equals(listing.getTicketId())
                || !"LOCKED".equals(ticket.getStatus()) || !listing.getSellerId().equals(ticket.getOwnerMemberId()))
            throw error(HttpStatus.CONFLICT, "양도 대상 티켓의 상태가 변경되었습니다.");
        ReservationItem item = reservationItemRepository.findById(ticket.getReservationItemId()).orElseThrow();
        Reservation reservation = reservationRepository.findById(item.getReservationId()).orElseThrow();
        PerformanceSession session = performanceSessionRepository.findById(reservation.getSessionId()).orElseThrow();
        if (!"VALID".equals(item.getStatus()) || !List.of("CONFIRMED", "PARTIALLY_CANCELLED").contains(reservation.getStatus()))
            throw error(HttpStatus.CONFLICT, "유효하지 않은 예매 티켓입니다.");
        if (discounts.requiresProof(item))
            throw error(HttpStatus.CONFLICT, "현장 증빙이 필요한 할인 티켓은 양도할 수 없습니다.");
        // 등록 후 회차가 앞당겨진 경우에도 현재 회차의 양도 마감을 적용한다.
        if (List.of("DRAFT", "CANCELLED", "COMPLETED").contains(session.getStatus())
                || !session.getStartsAt().minusMinutes(closingBeforeStartMinutes).isAfter(now))
            throw error(HttpStatus.CONFLICT, "양도할 수 없는 공연 회차입니다.");
    }

    // 기본 10분과 매물 마감 시각 중 더 이른 시각을 사용한다.
    private LocalDateTime calculatePaymentDeadline(TransferListing listing, LocalDateTime now) {
        LocalDateTime deadline = now.plusMinutes(paymentExpirationMinutes);
        return deadline.isBefore(listing.getExpiresAt()) ? deadline : listing.getExpiresAt();
    }

    // 거래 금액 스냅샷을 DTO로 변환하며 멱등성 키는 노출하지 않는다.
    private TransferOrderDTO orderDTO(TransferOrder order) {
        TransferOrderDTO dto = new TransferOrderDTO();
        dto.setListing(listingDTO(transferListingRepository.findById(order.getListingId()).orElseThrow(), true));
        dto.setTransferOrderId(id(order.getTransferOrderId())); dto.setOrderNo(order.getOrderNo());
        dto.setListingId(id(order.getListingId())); dto.setBuyerId(id(order.getBuyerId()));
        dto.setSaleAmount(order.getSaleAmount()); dto.setBuyerFeeAmount(order.getBuyerFeeAmount());
        dto.setSellerFeeAmount(order.getSellerFeeAmount()); dto.setReissueFeeAmount(order.getReissueFeeAmount());
        dto.setTotalAmount(order.getSaleAmount() + order.getBuyerFeeAmount() + order.getReissueFeeAmount());
        dto.setStatus(order.getStatus()); dto.setExpiresAt(instant(order.getExpiresAt()));
        dto.setAcceptedAt(instant(order.getAcceptedAt())); dto.setCompletedAt(instant(order.getCompletedAt()));
        dto.setCreatedAt(instant(order.getCreatedAt())); dto.setUpdatedAt(instant(order.getUpdatedAt()));
        return dto;
    }

    // 직접 철회: 결제 대기 또는 승인된 주문은 복구하지 않는다.
    @Transactional
    public TransferListingDTO cancel(String loginId, Long listingId) {
        Long actor = member(loginId).getMemberId();
        TransferListing initial = transferListingRepository.findById(listingId).orElseThrow();
        Ticket ticket = ticketRepository.findLockedByTicketId(initial.getTicketId()).orElseThrow();
        entityManager.refresh(ticket, LockModeType.PESSIMISTIC_WRITE);
        TransferListing listing = transferListingRepository.findLockedByListingId(listingId).orElseThrow();
        entityManager.refresh(listing, LockModeType.PESSIMISTIC_WRITE);
        if (!actor.equals(listing.getSellerId())) throw error(HttpStatus.FORBIDDEN, "판매자만 철회할 수 있습니다.");
        if (!close(ticket, listing, "CANCELLED", actor, utc(Instant.now())))
            throw error(HttpStatus.CONFLICT, "현재 철회할 수 없는 매물입니다.");
        return listingDTO(listing, false);
    }

    // 자동 만료: 후보 조회에는 잠금을 걸지 않고 매물마다 독립 트랜잭션을 실행한다.
    // SMTP 호출은 executeWithoutResult가 정상 반환한 뒤에만 수행한다.
    @Scheduled(fixedDelayString = "${transfer.expiration-interval-ms:60000}")
    public void expireListings() {
        expirePaymentOrders();
        var candidates = transferListingRepository.findTop100ByStatusInAndExpiresAtLessThanEqualOrderByExpiresAtAscListingIdAsc(
                List.of("OPEN"), utc(Instant.now()));
        TransactionTemplate tx = new TransactionTemplate(transactionManager);
        tx.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
        for (TransferListing candidate : candidates) {
            // 커밋 이후 사용할 값만 보관한다. 영속 Entity를 SMTP에 전달하지 않는다.
            TransferListingDTO[] mailListing = new TransferListingDTO[1];
            TransferPreviewDTO[] mailPreview = new TransferPreviewDTO[1];
            String[] email = new String[1];
            Instant[] expiredAt = new Instant[1];
            try {
                tx.executeWithoutResult(status -> {
                    Ticket ticket = ticketRepository.findLockedByTicketId(candidate.getTicketId()).orElseThrow();
                    entityManager.refresh(ticket, LockModeType.PESSIMISTIC_WRITE);
                    TransferListing listing = transferListingRepository.findLockedByListingId(candidate.getListingId()).orElseThrow();
                    entityManager.refresh(listing, LockModeType.PESSIMISTIC_WRITE);
                    Instant now = Instant.now();
                    if (listing.getExpiresAt().isAfter(utc(now)) || !close(ticket, listing, "EXPIRED", null, utc(now))) return;
                    expiredAt[0] = now;
                });
                if (expiredAt[0] == null) continue;
                // 환불 안내 계산 실패가 이미 커밋된 만료를 되돌리지 않도록 별도 조회한다.
                tx.executeWithoutResult(status -> {
                    TransferListing listing = transferListingRepository.findById(candidate.getListingId()).orElseThrow();
                    Ticket ticket = ticketRepository.findById(listing.getTicketId()).orElseThrow();
                    email[0] = memberRepository.findById(listing.getSellerId()).orElseThrow().getEmail();
                    mailListing[0] = listingDTO(listing, false);
                    mailPreview[0] = buildPreview(ticket, Instant.now());
                    if (!listing.getSellerId().equals(ticket.getOwnerMemberId())) mailPreview[0].setCancellable(false);
                });
                transferMailService.sendExpirationMail(email[0], mailListing[0], mailPreview[0], expiredAt[0]);
            } catch (RuntimeException e) {
                // 개별 매물 실패를 격리한다. 실패 사실은 서버 기본 오류 출력으로 확인한다.
                System.err.println("양도 만료 또는 안내 실패: listingId=" + candidate.getListingId() + ", " + e.getClass().getSimpleName());
            }
        }
    }

    // 결제 대기 주문의 만료 후보를 조회하고 주문별 독립 트랜잭션으로 처리한다.
    // 잠금 순서: ticket → transfer_listing → transfer_order → payment.
    private void expirePaymentOrders() {
        var candidates = transferOrderRepository
                .findByStatusAndExpiresAtLessThanEqualOrderByExpiresAtAscTransferOrderIdAsc(
                        "PENDING_PAYMENT", utc(Instant.now()));
        TransactionTemplate tx = new TransactionTemplate(transactionManager);
        tx.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
        for (TransferOrder candidate : candidates) {
            try {
                Long expiredListingId = tx.execute(status -> {
                    TransferListing initial = transferListingRepository.findById(candidate.getListingId()).orElseThrow();
                    Ticket ticket = ticketRepository.findLockedByTicketId(initial.getTicketId()).orElseThrow();
                    entityManager.refresh(ticket, LockModeType.PESSIMISTIC_WRITE);
                    TransferListing listing = transferListingRepository.findLockedByListingId(candidate.getListingId()).orElseThrow();
                    entityManager.refresh(listing, LockModeType.PESSIMISTIC_WRITE);
                    TransferOrder order = transferOrderRepository.findLockedByTransferOrderId(candidate.getTransferOrderId()).orElseThrow();
                    entityManager.refresh(order, LockModeType.PESSIMISTIC_WRITE);
                    LocalDateTime now = utc(Instant.now());
                    if (!listing.getListingId().equals(order.getListingId())
                            || !ticket.getTicketId().equals(listing.getTicketId())
                            || !"PENDING_PAYMENT".equals(order.getStatus()) || order.getExpiresAt().isAfter(now)
                            || !"LOCKED".equals(listing.getStatus()) || !"LOCKED".equals(ticket.getStatus())
                            || !listing.getSellerId().equals(ticket.getOwnerMemberId())) return null;
                    Payment payment = paymentRepository.findByTransferOrderIdAndStatusIn(
                            order.getTransferOrderId(), List.of("PENDING", "APPROVED")).orElse(null);
                    // 결제키가 저장된 거래는 외부 승인 결과가 확정될 때까지 잠금을 유지한다.
                    if (payment != null) {
                        entityManager.refresh(payment, LockModeType.PESSIMISTIC_WRITE);
                        if (!List.of("PENDING", "APPROVED").contains(payment.getStatus())) return null;
                        if ("APPROVED".equals(payment.getStatus()) || payment.getProviderTransactionId() != null) return null;
                        payment.setStatus("FAILED");
                        payment.setFailureCode("TRANSFER_ORDER_EXPIRED");
                        payment.setUpdatedAt(now);
                        PaymentHistory event = new PaymentHistory();
                        event.setPaymentId(payment.getPaymentId());
                        event.setEventType("FAILED");
                        event.setFromStatus("PENDING");
                        event.setToStatus("FAILED");
                        event.setResultCode("TRANSFER_ORDER_EXPIRED");
                        event.setOccurredAt(now);
                        paymentHistoryRepository.save(event);
                    }
                    order.setStatus("EXPIRED");
                    order.setUpdatedAt(now);
                    history(null, order.getTransferOrderId(), "PENDING_PAYMENT", "EXPIRED", "PAYMENT_EXPIRED", null, now);
                    boolean reopen = "PUBLIC".equals(listing.getMatchingType()) && listing.getExpiresAt().isAfter(now);
                    String next = reopen ? "OPEN" : "EXPIRED";
                    listing.setStatus(next);
                    listing.setUpdatedAt(now);
                    history(listing.getListingId(), null, "LOCKED", next, "PAYMENT_EXPIRED", null, now);
                    if (!reopen) {
                        ticket.setStatus("ACTIVE");
                        ticket.setUpdatedAt(now);
                        return listing.getListingId();
                    }
                    return null;
                });
                // SMTP는 만료 트랜잭션 커밋 이후 실행한다.
                if (expiredListingId != null) {
                    TransferListingDTO[] dto = new TransferListingDTO[1];
                    TransferPreviewDTO[] preview = new TransferPreviewDTO[1];
                    String[] email = new String[1];
                    tx.executeWithoutResult(status -> {
                        TransferListing listing = transferListingRepository.findById(expiredListingId).orElseThrow();
                        Ticket ticket = ticketRepository.findById(listing.getTicketId()).orElseThrow();
                        dto[0] = listingDTO(listing, false);
                        preview[0] = buildPreview(ticket, Instant.now());
                        if (!listing.getSellerId().equals(ticket.getOwnerMemberId())) preview[0].setCancellable(false);
                        email[0] = memberRepository.findById(listing.getSellerId()).orElseThrow().getEmail();
                    });
                    transferMailService.sendExpirationMail(email[0], dto[0], preview[0], dto[0].getUpdatedAt());
                }
            } catch (RuntimeException e) {
                System.err.println("양도 주문 만료 실패: orderId=" + candidate.getTransferOrderId() + ", " + e.getClass().getSimpleName());
            }
        }
    }

    // ticket, listing 잠금 이후 주문을 잠근다. 결제 상태가 불확실하면 변경하지 않는다.
    private boolean close(Ticket ticket, TransferListing listing, String target, Long actor, LocalDateTime now) {
        if (!ticket.getTicketId().equals(listing.getTicketId())
                || !"OPEN".equals(listing.getStatus()) || !"LOCKED".equals(ticket.getStatus())
                || !listing.getSellerId().equals(ticket.getOwnerMemberId())) return false;
        var order = transferOrderRepository.findLockedByListingIdAndStatusIn(listing.getListingId(), ACTIVE_ORDERS).orElse(null);
        if (order != null) entityManager.refresh(order, LockModeType.PESSIMISTIC_WRITE);
        if (order != null && !"PENDING_ACCEPTANCE".equals(order.getStatus())) return false;
        if (order != null) {
            history(null, order.getTransferOrderId(), order.getStatus(), target, target, actor, now);
            order.setStatus(target); order.setUpdatedAt(now);
        }
        history(listing.getListingId(), null, listing.getStatus(), target, target, actor, now);
        listing.setStatus(target); listing.setUpdatedAt(now);
        ticket.setStatus("ACTIVE"); ticket.setUpdatedAt(now);
        return true;
    }

    // 원예매 및 완료된 양도 주문에서 취득금액을 확인한다.
    // 재양도 티켓의 원예매 환불 권한은 미확정이므로 안내하지 않는다.
    private TransferPreviewDTO buildPreview(Ticket ticket, Instant now) {
        ReservationItem item = reservationItemRepository.findById(ticket.getReservationItemId()).orElseThrow();
        Reservation reservation = reservationRepository.findById(item.getReservationId()).orElseThrow();
        PerformanceSession session = performanceSessionRepository.findById(reservation.getSessionId()).orElseThrow();
        TransferPolicy policy = transferPolicyRepository.findByPerformanceIdAndStatus(session.getPerformanceId(), "ACTIVE").orElse(null);
        var completed = transferListingRepository.findByTicketIdAndStatusOrderByListingIdDesc(ticket.getTicketId(), "CLOSED")
                .stream().map(l -> transferOrderRepository.findByListingIdAndStatus(l.getListingId(), "COMPLETED"))
                .flatMap(Optional::stream).toList();
        long original = item.getFaceAmount() - item.getDiscountAmount();
        long acquisition = original;
        if (!completed.isEmpty()) {
            TransferOrder last = completed.getFirst();
            if (!last.getBuyerId().equals(ticket.getOwnerMemberId())) throw new IllegalStateException("티켓 소유권 이력 불일치");
            acquisition = last.getSaleAmount();
        }
        TransferPreviewDTO dto = new TransferPreviewDTO();
        dto.setTicketId(id(ticket.getTicketId())); dto.setStartsAt(instant(session.getStartsAt()));
        dto.setAcquisitionAmount(acquisition); dto.setPriceCapAmount(acquisition); dto.setCompletedTransferCount(completed.size());
        dto.setTransferable(false);
        if (policy != null) {
            dto.setTransferPolicy(policyDTO(policy));
            Instant cutoff = instant(session.getStartsAt()).minusSeconds(closingBeforeStartMinutes * 60);
            if (instant(policy.getClosesAt()).isBefore(cutoff)) cutoff = instant(policy.getClosesAt());
            dto.setLatestExpiresAt(cutoff);
            boolean allowed = "ACTIVE".equals(ticket.getStatus()) && "VALID".equals(item.getStatus())
                    && List.of("CONFIRMED", "PARTIALLY_CANCELLED").contains(reservation.getStatus())
                    && !List.of("CANCELLED", "COMPLETED", "DRAFT").contains(session.getStatus())
                    && !now.isBefore(instant(policy.getOpensAt())) && now.isBefore(cutoff)
                    && completed.isEmpty() && policy.getMaxTransferCount() > 0
                    && ("Y".equals(policy.getAllowFree()) || (acquisition > 0 && "Y".equals(policy.getAllowPaid())))
                    && !transferListingRepository.existsByTicketIdAndStatusIn(ticket.getTicketId(), ACTIVE_LISTINGS);
            dto.setTransferable(allowed);
        }
        if (discounts.requiresProof(item)) {
            dto.setTransferable(false);
            dto.setUnavailableReason("현장 증빙이 필요한 할인 티켓은 양도할 수 없습니다.");
        } else if (!completed.isEmpty()) dto.setUnavailableReason("양도받은 티켓은 다시 양도할 수 없습니다.");
        else if (!dto.getTransferable()) dto.setUnavailableReason("티켓 상태 또는 양도 정책상 등록할 수 없습니다.");
        dto.setCancellable(false);
        if (completed.isEmpty() && reservation.getMemberId().equals(ticket.getOwnerMemberId())
                && "ACTIVE".equals(ticket.getStatus()) && "VALID".equals(item.getStatus())
                && List.of("CONFIRMED", "PARTIALLY_CANCELLED").contains(reservation.getStatus())
                && !List.of("CANCELLED", "COMPLETED").contains(session.getStatus())) {
            cancellationService.applyRefundPreview(dto, reservation.getCancelPolicyId(), original,
                    reservation.getConfirmedAt(), session.getStartsAt(), session.getCancelClosesAt(), now);
        }
        return dto;
    }

    // 상태 변경 이력은 매물 또는 주문 중 하나의 FK만 저장한다.
    private void history(Long listingId, Long orderId, String from, String to, String reason, Long actor, LocalDateTime now) {
        TransferStatusHistory h = new TransferStatusHistory();
        h.setListingId(listingId); h.setTransferOrderId(orderId); h.setFromStatus(from); h.setToStatus(to);
        h.setReasonCode(reason); h.setActorId(actor); h.setOccurredAt(now); transferStatusHistoryRepository.save(h);
    }
    // 화면 조회 정보는 기존 공연/회차/좌석 테이블에서 구성한다.
    private TransferListingDTO listingDTO(TransferListing l, boolean publicView) {
        Ticket t = ticketRepository.findById(l.getTicketId()).orElseThrow();
        ReservationItem item = reservationItemRepository.findById(t.getReservationItemId()).orElseThrow();
        Reservation r = reservationRepository.findById(item.getReservationId()).orElseThrow();
        PerformanceSession s = performanceSessionRepository.findById(r.getSessionId()).orElseThrow();
        Performance p = performanceRepository.findById(s.getPerformanceId()).orElseThrow();
        SessionSeat ss = sessionSeatRepository.findById(item.getSessionSeatId()).orElseThrow();
        Seat seat = seatRepository.findById(ss.getSeatId()).orElseThrow();
        TransferPolicy policy = transferPolicyRepository.findById(l.getPolicyId()).orElseThrow();
        TransferListingDTO d = new TransferListingDTO();
        d.setListingId(id(l.getListingId())); d.setPolicyId(id(l.getPolicyId()));
        if (!publicView) {
            if ("DESIGNATED".equals(l.getMatchingType())) {
                transferOrderRepository.findByListingIdAndStatus(l.getListingId(), "PENDING_ACCEPTANCE")
                        .ifPresent(order -> d.setTransferOrderId(id(order.getTransferOrderId())));
            }
            d.setTicketId(id(l.getTicketId())); d.setSellerId(id(l.getSellerId())); d.setDesignatedMemberId(id(l.getDesignatedMemberId()));
        }
        d.setMatchingType(l.getMatchingType()); d.setPriceCapAmount(l.getPriceCapAmount()); d.setAskingPrice(l.getAskingPrice());
        d.setStatus(l.getStatus()); d.setExpiresAt(instant(l.getExpiresAt())); d.setCreatedAt(instant(l.getCreatedAt())); d.setUpdatedAt(instant(l.getUpdatedAt()));
        d.setPerformanceId(id(p.getPerformanceId())); d.setPerformanceTitle(p.getTitle()); d.setSessionId(id(s.getSessionId())); d.setStartsAt(instant(s.getStartsAt()));
        Venue venue = venueRepository.findById(p.getVenueId()).orElseThrow();
        d.setVenueName(venue.getVenueName());
        d.setRegionCode(venue.getRegionCode());
        d.setPosterPath(p.getPosterPath());
        d.setCategoryName(categoryRepository.findById(p.getCategoryId()).orElseThrow().getCategoryName());
        d.setCastDescription(p.getCastDescription());
        d.setFaceAmount(item.getFaceAmount());
        d.setGradeName(seatGradeRepository.findById(ss.getGradeId()).orElseThrow().getGradeName());
        d.setSeatLabel(String.join(" ", Objects.toString(seat.getFloorLabel(), ""), Objects.toString(seat.getSectionName(), ""), Objects.toString(seat.getRowLabel(), ""), Objects.toString(seat.getSeatNumber(), "")).trim());
        d.setBuyerFeeAmount(fee(l.getAskingPrice(), policy.getBuyerFeeRatePct())); d.setTotalAmount(l.getAskingPrice() + d.getBuyerFeeAmount());
        return d;
    }
    private TransferPolicyDTO policyDTO(TransferPolicy p) {
        return new TransferPolicyDTO(id(p.getPolicyId()), id(p.getPerformanceId()), p.getPolicyVersion(), p.getAllowFree(), p.getAllowPaid(), p.getAllowDesignated(), Math.min(1, p.getMaxTransferCount()), instant(p.getOpensAt()), instant(p.getClosesAt()), p.getReissueFeeAmount(), p.getBuyerFeeAmount(), p.getBuyerFeeRatePct(), p.getSellerFeeAmount(), p.getStatus(), instant(p.getCreatedAt()), instant(p.getUpdatedAt()));
    }
    private Member member(String loginId) {
        if (loginId == null) throw error(HttpStatus.UNAUTHORIZED, "로그인이 필요합니다.");
        return memberRepository.findByLoginIdAndStatus(loginId, "ACTIVE").orElseThrow(() -> error(HttpStatus.FORBIDDEN, "이용할 수 없는 회원입니다."));
    }
    private long fee(long price, BigDecimal rate) { return BigDecimal.valueOf(price).multiply(rate).movePointLeft(2).setScale(0, RoundingMode.DOWN).longValueExact(); }
    private String id(Long value) { return value == null ? null : value.toString(); }
    private Instant instant(LocalDateTime value) { return value == null ? null : value.toInstant(ZoneOffset.UTC); }
    private LocalDateTime utc(Instant value) { return LocalDateTime.ofInstant(value, ZoneOffset.UTC); }
    private ResponseStatusException error(HttpStatus status, String message) { return new ResponseStatusException(status, message); }

    // 결제 확정 이후 별도 트랜잭션에서 처리한다. 중간 실패 시 PAID부터 다시 시작한다.
    @TransactionalEventListener
    public void afterPayment(PaidOrder event) {
        TransactionTemplate tx = new TransactionTemplate(transactionManager);
        tx.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
        try {
            Long settlementId = tx.execute(status -> complete(event.id()));
            if (settlementId != null) settlements.pay(settlementId);
        } catch (RuntimeException e) {
            System.getLogger(getClass().getName()).log(System.Logger.Level.WARNING,
                    "양도 후속 처리 재확인 필요. 주문 " + event.id() + " / " + e.getClass().getSimpleName());
        }
    }

    @Scheduled(fixedDelay = 30000)
    public void recoverPaidOrders() {
        for (TransferOrder order : transferOrderRepository.findByStatusOrderByTransferOrderIdAsc("PAID")) {
            afterPayment(new PaidOrder(order.getTransferOrderId()));
        }
    }

    private Long complete(Long orderId) {
        TransferOrder reference = transferOrderRepository.findById(orderId).orElseThrow();
        TransferListing source = transferListingRepository.findById(reference.getListingId()).orElseThrow();
        Ticket ticket = ticketRepository.findLockedByTicketId(source.getTicketId()).orElseThrow();
        TransferListing listing = transferListingRepository.findLockedByListingId(source.getListingId()).orElseThrow();
        entityManager.refresh(listing, LockModeType.PESSIMISTIC_WRITE);
        TransferOrder order = transferOrderRepository.findLockedByTransferOrderId(orderId).orElseThrow();
        entityManager.refresh(order, LockModeType.PESSIMISTIC_WRITE);
        if ("COMPLETED".equals(order.getStatus())) return null;

        Long seller = listing.getSellerId();
        Long buyer = order.getBuyerId();
        ReservationItem item = reservationItemRepository.findById(ticket.getReservationItemId()).orElseThrow();
        Reservation reservation = reservationRepository.findById(item.getReservationId()).orElseThrow();
        PerformanceSession session = performanceSessionRepository.findById(reservation.getSessionId()).orElseThrow();
        if (!"PAID".equals(order.getStatus()) || !"LOCKED".equals(listing.getStatus())
                || !"LOCKED".equals(ticket.getStatus()) || !seller.equals(ticket.getOwnerMemberId())
                || buyer.equals(seller) || !order.getListingId().equals(listing.getListingId())
                || !listing.getTicketId().equals(ticket.getTicketId())
                || !listing.getAskingPrice().equals(order.getSaleAmount())
                || order.getBuyerAgreedAt() == null || listing.getSellerAgreedAt() == null
                || ("DESIGNATED".equals(listing.getMatchingType()) && !buyer.equals(listing.getDesignatedMemberId()))
                || !"VALID".equals(item.getStatus()) || !"ACTIVE".equals(memberRepository.findById(buyer).orElseThrow().getStatus())
                || !List.of("CONFIRMED", "PARTIALLY_CANCELLED").contains(reservation.getStatus())
                || List.of("CANCELLED", "COMPLETED", "DRAFT").contains(session.getStatus())) {
            throw new IllegalStateException("양도 대상 상태 불일치");
        }
        long amount = order.getSaleAmount() + order.getBuyerFeeAmount() + order.getReissueFeeAmount();
        if (amount > 0) {
            Payment approved = paymentRepository.findByTransferOrderIdAndStatusIn(orderId, List.of("APPROVED")).orElseThrow();
            if (!buyer.equals(approved.getPayerMemberId()) || amount != approved.getAmount())
                throw new IllegalStateException("양도 결제 정보 불일치");
        }

        LocalDateTime now = utc(Instant.now());
        Long oldId = codes.revokeForTransfer(ticket, now);
        ticket.setOwnerMemberId(buyer);
        Long newId = codes.reissueForTransfer(ticket, oldId, now);
        ticket.setStatus("ACTIVE");
        ticket.setUpdatedAt(now);

        TicketTransferHistory entry = new TicketTransferHistory();
        entry.setTransferOrderId(orderId);
        entry.setTicketId(ticket.getTicketId());
        entry.setFromMemberId(seller);
        entry.setToMemberId(buyer);
        entry.setOldAccessCodeId(oldId);
        entry.setNewAccessCodeId(newId);
        entry.setOccurredAt(now);
        transfers.save(entry);

        order.setStatus("COMPLETED");
        order.setCompletedAt(now);
        order.setUpdatedAt(now);
        listing.setStatus("CLOSED");
        listing.setUpdatedAt(now);
        history(null, orderId, "PAID", "COMPLETED", "TRANSFER_COMPLETED", buyer, now);
        history(listing.getListingId(), null, "LOCKED", "CLOSED", "TRANSFER_COMPLETED", buyer, now);
        notices.create(seller, "TRANSFER", "티켓 양도 완료", "주문 " + orderId + "의 티켓을 구매자에게 전달했습니다.");
        notices.create(buyer, "TRANSFER", "티켓 수령 완료", "주문 " + orderId + "의 입장 QR을 내 티켓에서 확인하세요.");
        return amount == 0 ? null : settlements.create(order, seller, now);
    }

    // 탈퇴 처리와 새 거래가 동시에 진행되지 않도록 회원을 먼저 잠근다.
    private Member transferMember(String loginId) {
        Member member = memberRepository.findMemberByLoginId(loginId)
                .filter(m -> "ACTIVE".equals(m.getStatus()))
                .orElseThrow(() -> error(HttpStatus.FORBIDDEN, "이용할 수 없는 회원입니다."));
        restrictions.validateRestriction(member.getMemberId(), "TRANSFER");
        return member;
    }
}
