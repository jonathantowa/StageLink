package com.stagelink.api.cancellation.service;

import com.stagelink.api.cancellation.dto.CancellationFeeRuleDTO;
import com.stagelink.api.cancellation.entity.CancellationFeeRule;
import com.stagelink.api.cancellation.entity.CancellationPolicy;
import com.stagelink.api.cancellation.repository.CancellationFeeRuleRepository;
import com.stagelink.api.cancellation.repository.CancellationPolicyRepository;
import com.stagelink.api.transfer.dto.TransferPreviewDTO;

import com.stagelink.api.cancellation.dto.CancellationDTO;
import com.stagelink.api.cancellation.dto.CancellationItemDTO;
import com.stagelink.api.cancellation.dto.RefundDTO;
import com.stagelink.api.cancellation.entity.Cancellation;
import com.stagelink.api.cancellation.repository.CancellationRepository;
import com.stagelink.api.cancellation.repository.CancellationItemRepository;
import com.stagelink.api.cancellation.repository.RefundRepository;
import com.stagelink.api.member.repository.MemberRepository;
import com.stagelink.api.reservation.repository.ReservationRepository;

import com.stagelink.api.cancellation.dto.CancellationRequestDTO;
import com.stagelink.api.cancellation.entity.CancellationItem;
import com.stagelink.api.cancellation.entity.Refund;
import com.stagelink.api.reservation.entity.Reservation;
import com.stagelink.api.reservation.entity.ReservationItem;
import com.stagelink.api.reservation.repository.ReservationItemRepository;
import com.stagelink.api.reservation.repository.SessionSeatRepository;
import com.stagelink.api.ticket.entity.Ticket;
import com.stagelink.api.ticket.repository.TicketRepository;
import com.stagelink.api.ticket.repository.TicketAccessCodeRepository;
import com.stagelink.api.transfer.repository.TicketTransferHistoryRepository;
import com.stagelink.api.transfer.repository.TransferListingRepository;
import com.stagelink.api.transfer.repository.TransferOrderRepository;
import com.stagelink.api.transfer.repository.TransferStatusHistoryRepository;
import com.stagelink.api.transfer.entity.TransferStatusHistory;
import com.stagelink.api.payment.repository.PaymentRepository;
import com.stagelink.api.performance.repository.PerformanceSessionRepository;
import com.stagelink.api.performance.entity.PerformanceSession;
import com.stagelink.api.notification.service.NotificationService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;

import java.util.List;

// 취소 정책 및 기간별 취소 수수료 계산을 담당한다.
//
// 사용 테이블:
// 1. cancellation_policy
// 2. cancellation_fee_rule
// 3. cancellation, cancellation_item, refund (본인 예매 내역 조회)
//
// 원예매자가 직접 보유한 티켓의 부분 취소와 회차별 자동 모의 환불을 처리한다.
//
// 자동 환불은 수행하지 않는다.
@Service
@RequiredArgsConstructor
public class CancellationService {

    private final ReservationItemRepository items;
    private final SessionSeatRepository seats;
    private final TicketRepository tickets;
    private final TicketAccessCodeRepository codes;
    private final TicketTransferHistoryRepository transfers;
    private final TransferListingRepository listings;
    private final TransferOrderRepository orders;
    private final TransferStatusHistoryRepository history;
    private final PaymentRepository payments;
    private final PerformanceSessionRepository sessions;
    private final NotificationService notifications;
    private final EntityManager entityManager;
    private final MemberRepository memberRepository;
    private final ReservationRepository reservationRepository;
    private final CancellationRepository cancellationRepository;
    private final CancellationItemRepository cancellationItemRepository;
    private final RefundRepository refundRepository;
    private final CancellationPolicyRepository cancellationPolicyRepository;
    private final CancellationFeeRuleRepository cancellationFeeRuleRepository;

    // DB의 시간은 UTC를 기준으로 저장하지만,
    // 공연일까지 남은 일수는 국내 공연 기준인 한국 시간으로 계산한다.
    private static final ZoneId KOREA_ZONE = ZoneId.of("Asia/Seoul");

    // 취소 수수료 변경 전에 판매자가 직접 환불 여부를
    // 결정할 수 있도록 확보하는 시간(분).
    @Value("${transfer.refund-buffer-minutes:60}")
    private long refundBufferMinutes;


    // ==================================================
    // 1. 양도 등록 시 예상 환불정보 계산
    // ==================================================

    // 처리 순서:
    // 1. 예매 당시 적용된 취소 정책 조회
    // 2. 해당 정책의 전체 취소 수수료 규칙 조회
    // 3. 현재 취소 가능 여부 확인
    // 4. 현재 적용되는 수수료 규칙 계산
    // 5. 현재 예상 환불금액 계산
    // 6. 다음 수수료 변경 시각 및 예상 환불금액 계산
    // 7. 권장 양도 마감 시각 계산
    //
    // 조회 및 계산만 수행하므로 읽기 전용 트랜잭션을 사용한다.
    // DB 상태 변경 및 외부 결제 API 호출은 수행하지 않는다.
    @Transactional(readOnly = true)
    public void applyRefundPreview(
            TransferPreviewDTO preview,
            Long policyId,
            long refundableBaseAmount,
            LocalDateTime bookedAt,
            LocalDateTime startsAt,
            LocalDateTime cancelClosesAt,
            Instant now
    ) {

        // 예매 당시 적용된 정책을 조회한다.
        // 현재 활성 정책으로 변경하지 않는다.
        CancellationPolicy policy =
                cancellationPolicyRepository.findById(policyId)
                        .orElseThrow(() ->
                                new IllegalStateException(
                                        "예매에 적용된 취소 정책이 존재하지 않습니다."
                                )
                        );

        // 취소 수수료 규칙 전체를 한 번에 조회한다.
        List<CancellationFeeRule> rules =
                cancellationFeeRuleRepository
                        .findByPolicyIdOrderByDaysBeforeMinDesc(policyId);

        if (rules.isEmpty()) {
            throw new IllegalStateException(
                    "취소 수수료 규칙이 존재하지 않습니다."
            );
        }

        if (refundableBaseAmount < 0) {
            throw new IllegalArgumentException(
                    "환불 기준 금액은 0원 이상이어야 합니다."
            );
        }

        Instant performanceStart = toInstant(startsAt);
        Instant cancellationDeadline = toInstant(cancelClosesAt);

        // 취소 마감은 공연 시작 시각을 초과할 수 없다.
        Instant effectiveDeadline =
                earlierOf(cancellationDeadline, performanceStart);

        preview.setRefundableBaseAmount(refundableBaseAmount);
        preview.setCancelClosesAt(effectiveDeadline);

        preview.setCancellationFeeRules(
                rules.stream()
                        .map(this::toDTO)
                        .toList()
        );

        // 이미 취소 가능 기간이 종료된 경우
        // 양도 가능 여부와 별개로 원예매 환불은 불가능하다.
        boolean cancellable = now.isBefore(effectiveDeadline);

        preview.setCancellable(cancellable);

        if (!cancellable) {

            // 취소 불가능 상태에서는 환불 수수료를
            // 실제로 부과하는 것이 아니므로 NULL로 전달한다.
            preview.setCurrentCancelFeeAmount(null);
            preview.setCurrentRefundAmount(0L);

            return;
        }

        // 공연일까지 남은 일수를 한국 시간으로 계산한다.
        long daysBefore = calculateDaysBefore(
                performanceStart,
                now
        );

        CancellationFeeRule currentRule =
                findApplicableRule(rules, daysBefore);

        preview.setCurrentFeeRule(toDTO(currentRule));

        // 예매 당일 무료 취소 정책 확인.
        boolean sameDayFree =
                isSameDayFree(policy, bookedAt, now);

        long currentFee = sameDayFree
                ? 0L
                : calculateCancelFee(
                refundableBaseAmount,
                currentRule
        );

        preview.setCurrentCancelFeeAmount(currentFee);

        preview.setCurrentRefundAmount(
                refundableBaseAmount - currentFee
        );

        // 다음 취소 수수료 변경 시각 및 권장 양도 마감 계산.
        applyNextFeePreview(
                preview,
                rules,
                policy,
                refundableBaseAmount,
                bookedAt,
                performanceStart,
                effectiveDeadline,
                now,
                currentFee
        );
    }


    // ==================================================
    // 2. 공연일까지 남은 일수 계산
    // ==================================================

    // 단순히 남은 시간을 24시간으로 나누지 않는다.
    // 한국 시간 기준 현재 날짜와 공연 날짜의 차이를 계산한다.
    //
    // 예:
    // 공연일: 12월 31일
    // 현재일: 12월 21일
    // 잔여 일수: 10일
    public long calculateDaysBefore(
            Instant performanceStart,
            Instant now
    ) {

        LocalDate performanceDate =
                performanceStart.atZone(KOREA_ZONE)
                        .toLocalDate();

        LocalDate currentDate =
                now.atZone(KOREA_ZONE)
                        .toLocalDate();

        return ChronoUnit.DAYS.between(
                currentDate,
                performanceDate
        );
    }


    // ==================================================
    // 3. 현재 적용되는 취소 수수료 규칙 조회
    // ==================================================

    // days_before_min과 days_before_max 사이에
    // 현재 잔여 일수가 포함되는 규칙을 선택한다.
    //
    // days_before_max가 NULL이면 최대 일수 제한이 없다.
    //
    // 규칙이 없거나 중복되는 경우 임의의 수수료를 적용하지 않는다.
    private CancellationFeeRule findApplicableRule(
            List<CancellationFeeRule> rules,
            long daysBefore
    ) {

        List<CancellationFeeRule> matchedRules =
                rules.stream()
                        .filter(rule ->
                                daysBefore >= rule.getDaysBeforeMin()
                        )
                        .filter(rule ->
                                rule.getDaysBeforeMax() == null
                                        || daysBefore <= rule.getDaysBeforeMax()
                        )
                        .toList();

        if (matchedRules.size() != 1) {
            throw new IllegalStateException(
                    "취소 수수료 적용 구간이 누락되었거나 중복되었습니다."
            );
        }

        return matchedRules.getFirst();
    }


    // ==================================================
    // 4. 취소 수수료 금액 계산
    // ==================================================

    // RATE: 환불 기준 금액 × 수수료율 / 100
    // FIXED: 정책에 등록된 정액 수수료
    //
    // 정률 수수료는 원 단위 미만을 절사한다.
    // 취소 수수료가 환불 기준 금액을 초과하지 않도록 제한한다.
    //
    // 예:
    // 실구매금액 150,000원
    // 취소 수수료율 30%
    // 취소 수수료 45,000원
    // 예상 환불금액 105,000원
    public long calculateCancelFee(
            long refundableBaseAmount,
            CancellationFeeRule rule
    ) {

        if (refundableBaseAmount < 0) {
            throw new IllegalArgumentException(
                    "환불 기준 금액이 올바르지 않습니다."
            );
        }

        long fee;

        switch (rule.getFeeType()) {

            case "RATE" -> {

                fee = BigDecimal.valueOf(refundableBaseAmount)
                        .multiply(rule.getFeeRatePct())
                        .movePointLeft(2)
                        .setScale(0, RoundingMode.DOWN)
                        .longValueExact();
            }

            case "FIXED" -> {

                fee = rule.getFeeFixedAmount();
            }

            default -> throw new IllegalStateException(
                    "지원하지 않는 취소 수수료 유형입니다."
            );
        }

        return Math.min(
                refundableBaseAmount,
                Math.max(0L, fee)
        );
    }


    // ==================================================
    // 5. 예매 당일 무료 취소 여부
    // ==================================================

    // same_day_free가 Y인 정책에 한하여
    // 예매 날짜와 현재 날짜가 같으면 무료 취소를 적용한다.
    //
    // 공연 회차의 취소 가능 마감 시각을 초과한 경우에는
    // 상위 메서드에서 이미 취소 불가능으로 처리한다.
    private boolean isSameDayFree(
            CancellationPolicy policy,
            LocalDateTime bookedAt,
            Instant now
    ) {

        if (!"Y".equals(policy.getSameDayFree())
                || bookedAt == null) {
            return false;
        }

        LocalDate bookedDate =
                toInstant(bookedAt)
                        .atZone(KOREA_ZONE)
                        .toLocalDate();

        LocalDate currentDate =
                now.atZone(KOREA_ZONE)
                        .toLocalDate();

        return bookedDate.equals(currentDate);
    }


    // ==================================================
    // 6. 다음 취소 수수료 변경 시각 계산
    // ==================================================

    // 공연일을 기준으로 각 수수료 구간이 시작되는
    // 한국 시간 00:00을 계산한다.
    //
    // 예매 당일 무료 정책이 종료되는 시각도 확인한다.
    //
    // 현재보다 실제 취소 수수료가 증가하는 첫 시점을 찾고,
    // 해당 시점의 1시간 전을 권장 양도 마감으로 설정한다.
    //
    // 취소 마감이 먼저 도래하면 취소 마감 시각을 기준으로
    // 권장 양도 마감 시각을 계산한다.
    private void applyNextFeePreview(
            TransferPreviewDTO preview,
            List<CancellationFeeRule> rules,
            CancellationPolicy policy,
            long refundableBaseAmount,
            LocalDateTime bookedAt,
            Instant performanceStart,
            Instant cancellationDeadline,
            Instant now,
            long currentFee
    ) {

        LocalDate performanceDate =
                performanceStart.atZone(KOREA_ZONE)
                        .toLocalDate();

        // 각 수수료 구간의 시작 시각을 계산한다.
        List<Instant> changeTimes =
                new java.util.ArrayList<>();

        for (CancellationFeeRule rule : rules) {

            Integer maxDays = rule.getDaysBeforeMax();

            // 최대 잔여 일수 제한이 없는 최초 구간은 제외한다.
            if (maxDays == null) {
                continue;
            }

            Instant changeTime =
                    performanceDate.minusDays(maxDays)
                            .atStartOfDay(KOREA_ZONE)
                            .toInstant();

            changeTimes.add(changeTime);
        }

        // 예매 당일 무료 정책의 종료 시각도 변경 후보에 포함한다.
        if (isSameDayFree(policy, bookedAt, now)) {

            Instant freeCancellationEnds =
                    now.atZone(KOREA_ZONE)
                            .toLocalDate()
                            .plusDays(1)
                            .atStartOfDay(KOREA_ZONE)
                            .toInstant();

            changeTimes.add(freeCancellationEnds);
        }

        List<Instant> futureChanges =
                changeTimes.stream()
                        .filter(time -> time.isAfter(now))
                        .filter(time ->
                                time.isBefore(cancellationDeadline)
                        )
                        .distinct()
                        .sorted()
                        .toList();

        // 현재보다 실제 수수료가 증가하는 첫 번째 시각을 찾는다.
        for (Instant changeTime : futureChanges) {

            long nextDaysBefore =
                    calculateDaysBefore(
                            performanceStart,
                            changeTime
                    );

            CancellationFeeRule nextRule =
                    findApplicableRule(
                            rules,
                            nextDaysBefore
                    );

            long nextFee =
                    isSameDayFree(policy, bookedAt, changeTime)
                            ? 0L
                            : calculateCancelFee(
                            refundableBaseAmount,
                            nextRule
                    );

            // 수수료가 동일하거나 감소하면 다음 구간을 확인한다.
            if (nextFee <= currentFee) {
                continue;
            }

            preview.setNextFeeRule(toDTO(nextRule));
            preview.setNextFeeStartsAt(changeTime);
            preview.setNextCancelFeeAmount(nextFee);

            preview.setNextRefundAmount(
                    refundableBaseAmount - nextFee
            );

            setRecommendedExpiresAt(
                    preview,
                    changeTime,
                    now
            );

            return;
        }

        // 취소 가능 기간 안에 수수료가 증가하는 구간이 없으면
        // 최종 취소 마감 시각을 기준으로 권장 시간을 계산한다.
        setRecommendedExpiresAt(
                preview,
                cancellationDeadline,
                now
        );
    }


    // ==================================================
    // 7. 권장 양도 마감 시각 계산
    // ==================================================

    // 다음 수수료 증가 시각 또는 취소 마감 시각에서
    // 설정된 환불 결정 여유 시간(기본 60분)을 차감한다.
    //
    // 권장 마감은 정책상 최종 양도 마감을 초과할 수 없다.
    // 이미 권장 시간이 지났다면 NULL을 전달한다.
    //
    // 권장 시각은 강제 마감이 아니며,
    // 판매자가 직접 양도 마감 시각을 선택한다.
    private void setRecommendedExpiresAt(
            TransferPreviewDTO preview,
            Instant boundary,
            Instant now
    ) {

        Instant recommended =
                boundary.minus(
                        refundBufferMinutes,
                        ChronoUnit.MINUTES
                );

        if (preview.getLatestExpiresAt() != null) {

            recommended = earlierOf(
                    recommended,
                    preview.getLatestExpiresAt()
            );
        }

        if (recommended.isAfter(now)) {

            preview.setRecommendedExpiresAt(recommended);

        } else {

            preview.setRecommendedExpiresAt(null);
        }
    }


    // ==================================================
    // 8. Entity → DTO 변환
    // ==================================================

    // DB 내부 식별자는 Long으로 관리하고,
    // API 응답에서는 문자열로 변환한다.
    //
    // DB의 UTC LocalDateTime은 ISO 8601 응답을 위해
    // Instant로 변환한다.
    private CancellationFeeRuleDTO toDTO(
            CancellationFeeRule rule
    ) {

        CancellationFeeRuleDTO dto =
                new CancellationFeeRuleDTO();

        dto.setRuleId(
                String.valueOf(rule.getRuleId())
        );

        dto.setPolicyId(
                String.valueOf(rule.getPolicyId())
        );

        dto.setDaysBeforeMin(rule.getDaysBeforeMin());
        dto.setDaysBeforeMax(rule.getDaysBeforeMax());

        dto.setFeeType(rule.getFeeType());
        dto.setFeeRatePct(rule.getFeeRatePct());
        dto.setFeeFixedAmount(rule.getFeeFixedAmount());

        dto.setCreatedAt(
                toInstant(rule.getCreatedAt())
        );

        dto.setUpdatedAt(
                toInstant(rule.getUpdatedAt())
        );

        return dto;
    }


    // ==================================================
    // 9. 시간 변환 및 비교
    // ==================================================

    private Instant toInstant(LocalDateTime dateTime) {

        return dateTime == null
                ? null
                : dateTime.toInstant(ZoneOffset.UTC);
    }

    private Instant earlierOf(
            Instant first,
            Instant second
    ) {

        return first.isBefore(second)
                ? first
                : second;
    }

    // 로그인 회원의 원예매에 연결된 취소 이력만 조회한다.
    // 양도로 취득한 티켓의 환불은 원예매자에게 공개하지 않는다.
    @Transactional(readOnly = true)
    public List<CancellationDTO> selectCancellations(String loginId, Long reservationId) {
        Long memberId = findActiveMemberId(loginId);
        reservationRepository.findByReservationIdAndMemberId(reservationId, memberId)
                .orElseThrow(this::notFound);

        return cancellationRepository.findByReservationIdOrderByCancellationIdDesc(reservationId)
                .stream()
                .map(this::toCancellationDTO)
                .toList();
    }

    // 부분 취소에 포함된 예매 상세별 환불 기준 금액과 취소 수수료를 조회한다.
    @Transactional(readOnly = true)
    public List<CancellationItemDTO> selectCancellationItems(String loginId, Long cancellationId) {
        validateCancellationOwner(loginId, cancellationId);
        return cancellationItemRepository.findByCancellationIdOrderByReservationItemIdAsc(cancellationId)
                .stream()
                .map(item -> new CancellationItemDTO(
                        item.getCancellationItemId().toString(),
                        item.getCancellationId().toString(),
                        item.getReservationItemId().toString(),
                        item.getRefundableBaseAmount(),
                        item.getCancelFeeAmount(),
                        toInstant(item.getCreatedAt())
                ))
                .toList();
    }

    // 무료 예매 등 환불 대상 금액이 없는 경우 빈 목록을 반환한다.
    @Transactional(readOnly = true)
    public List<RefundDTO> selectRefunds(String loginId, Long cancellationId) {
        validateCancellationOwner(loginId, cancellationId);
        return refundRepository.findByCancellationIdOrderByRefundIdAsc(cancellationId)
                .stream()
                .map(refund -> new RefundDTO(
                        refund.getRefundId().toString(),
                        refund.getRefundNo(),
                        refund.getCancellationId().toString(),
                        refund.getPaymentId().toString(),
                        refund.getAmount(),
                        refund.getStatus(),
                        refund.getFailureCode(),
                        refund.getCompletedAt() == null ? null : toInstant(refund.getCompletedAt()),
                        toInstant(refund.getCreatedAt()),
                        toInstant(refund.getUpdatedAt())
                ))
                .toList();
    }

    private Long findActiveMemberId(String loginId) {
        return memberRepository.findByLoginIdAndStatus(loginId, "ACTIVE")
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "로그인이 필요합니다."))
                .getMemberId();
    }

    @Transactional(readOnly = true)
    public List<CancellationDTO> myCancellations(String loginId) {
        Long memberId = findActiveMemberId(loginId);
        var reservationIds = reservationRepository.findByMemberIdOrderByCreatedAtDescReservationIdDesc(memberId)
                .stream().map(Reservation::getReservationId).toList();
        var orderIds = orders.findByBuyerIdOrderByCreatedAtDescTransferOrderIdDesc(memberId)
                .stream().map(order -> order.getTransferOrderId()).toList();
        return cancellationRepository.findByReservationIdInOrTransferOrderIdInOrderByCancellationIdDesc(
                reservationIds, orderIds).stream().map(this::toCancellationDTO).toList();
    }

    private void validateCancellationOwner(String loginId, Long cancellationId) {
        Long memberId = findActiveMemberId(loginId);
        Cancellation cancellation = cancellationRepository.findById(cancellationId)
                .orElseThrow(this::notFound);
        if (cancellation.getTransferOrderId() != null) {
            orders.findById(cancellation.getTransferOrderId())
                    .filter(order -> memberId.equals(order.getBuyerId())).orElseThrow(this::notFound);
            return;
        }
        if (cancellation.getReservationId() == null) throw notFound();
        reservationRepository.findByReservationIdAndMemberId(cancellation.getReservationId(), memberId)
                .orElseThrow(this::notFound);
    }

    private ResponseStatusException notFound() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "예매 또는 취소 내역을 찾을 수 없습니다.");
    }

    private CancellationDTO toCancellationDTO(Cancellation cancellation) {
        CancellationDTO dto = new CancellationDTO();
        dto.setCancellationId(cancellation.getCancellationId().toString());
        dto.setCancellationNo(cancellation.getCancellationNo());
        if (cancellation.getReservationId() != null) dto.setReservationId(cancellation.getReservationId().toString());
        if (cancellation.getTransferOrderId() != null) dto.setTransferOrderId(cancellation.getTransferOrderId().toString());
        dto.setReasonDetail(cancellation.getReasonDetail());
        dto.setReasonCode(cancellation.getReasonCode());
        dto.setStatus(cancellation.getStatus());
        if (cancellation.getCompletedAt() != null) {
            dto.setCompletedAt(toInstant(cancellation.getCompletedAt()));
        }
        dto.setCreatedAt(toInstant(cancellation.getCreatedAt()));
        dto.setUpdatedAt(toInstant(cancellation.getUpdatedAt()));
        return dto;
    }

    // 예매 상세별 금액을 먼저 계산하고 선택한 티켓의 결과만 합산한다.
    public record Quote(String reservationItemId, long baseAmount, long fee, long refundAmount) {}

    private ResponseStatusException conflict(String message) {
        return new ResponseStatusException(HttpStatus.CONFLICT, message);
    }

    @Transactional(readOnly = true)
    public List<Quote> previewCancellation(String loginId, Long id, List<String> selected) {
        Reservation booking = reservationRepository.findByReservationIdAndMemberId(id, findActiveMemberId(loginId))
                .orElseThrow(this::notFound);
        return quote(booking, selected, false);
    }

    private List<Quote> quote(Reservation booking, List<String> selected, boolean lock) {
        if (!List.of("CONFIRMED", "PARTIALLY_CANCELLED").contains(booking.getStatus())
                || selected == null || selected.isEmpty() || selected.stream().distinct().count() != selected.size())
            throw conflict("취소할 티켓을 다시 선택해 주세요.");
        var session = sessions.findById(booking.getSessionId()).orElseThrow(this::notFound);
        if (List.of("DRAFT", "CANCELLED", "COMPLETED").contains(session.getStatus())) throw notFound();
        var rows = items.findByReservationIdOrderBySessionSeatIdAsc(booking.getReservationId()).stream()
                .filter(i -> selected.contains(i.getReservationItemId().toString())).toList();
        if (rows.size() != selected.size()) throw notFound();
        var issued = tickets.findByReservationItemIdInOrderByTicketIdAsc(rows.stream().map(ReservationItem::getReservationItemId).toList());
        if (issued.size() != rows.size()) throw conflict("발급된 티켓을 확인해 주세요.");
        for (Ticket ticket : issued) {
            if (lock) entityManager.refresh(ticket, LockModeType.PESSIMISTIC_WRITE);
            if (!booking.getMemberId().equals(ticket.getOwnerMemberId()) || !"ACTIVE".equals(ticket.getStatus())
                    || !transfers.findByTicketIdOrderByOccurredAtDescEventIdDesc(ticket.getTicketId()).isEmpty())
                throw conflict("양도 중이거나 양도·사용이 완료된 티켓은 취소할 수 없습니다.");
        }
        Instant now = Instant.now();
        return rows.stream().map(item -> {
            if (!"VALID".equals(item.getStatus())) throw conflict("취소할 수 없는 예매 상세입니다.");
            long base = item.getFaceAmount() - item.getDiscountAmount();
            TransferPreviewDTO preview = new TransferPreviewDTO();
            applyRefundPreview(preview, booking.getCancelPolicyId(), base, booking.getConfirmedAt(),
                    session.getStartsAt(), session.getCancelClosesAt(), now);
            if (!Boolean.TRUE.equals(preview.getCancellable())) throw conflict("취소 가능 시간이 지났습니다.");
            return new Quote(item.getReservationItemId().toString(), base,
                    preview.getCurrentCancelFeeAmount(), preview.getCurrentRefundAmount());
        }).toList();
    }

    @Transactional
    public CancellationDTO requestCancellation(String loginId, Long id, CancellationRequestDTO request) {
        Long owner = findActiveMemberId(loginId);
        var booking = reservationRepository.findLockedByReservationId(id)
                .filter(r -> owner.equals(r.getMemberId())).orElseThrow(this::notFound);
        var old = cancellationRepository.findByIdempotencyKey(request.getIdempotencyKey());
        if (old.isPresent()) {
            Cancellation saved = old.get();
            var prior = cancellationItemRepository.findByCancellationIdOrderByReservationItemIdAsc(saved.getCancellationId())
                    .stream().map(i -> i.getReservationItemId().toString()).sorted().toList();
            if (!id.equals(saved.getReservationId()) || !owner.equals(saved.getRequestedBy())
                    || !"USER_REQUEST".equals(saved.getReasonCode())
                    || !prior.equals(request.getReservationItemIds().stream().sorted().toList()))
                throw conflict("다른 취소에 사용된 요청 번호입니다.");
            return toCancellationDTO(saved);
        }
        List<Quote> selected = quote(booking, request.getReservationItemIds(), true);
        if (request.getExpectedRefundAmount() != null
                && selected.stream().mapToLong(Quote::refundAmount).sum() != request.getExpectedRefundAmount())
            throw conflict("예상 환불액이 변경되었습니다. 금액을 다시 확인해 주세요.");
        Cancellation result = complete(booking, null, owner, owner, selected, "USER_REQUEST",
                request.getReasonDetail(), request.getIdempotencyKey());
        updateBooking(booking);
        return toCancellationDTO(result);
    }

    private void updateBooking(Reservation booking) {
        boolean remaining = items.findByReservationIdOrderBySessionSeatIdAsc(booking.getReservationId())
                .stream().anyMatch(i -> "VALID".equals(i.getStatus()));
        booking.setStatus(remaining ? "PARTIALLY_CANCELLED" : "CANCELLED");
        booking.setUpdatedAt(LocalDateTime.now(ZoneOffset.UTC));
    }

    // 모의 환불, 티켓 무효화, 좌석 반환과 알림 등록을 동일 트랜잭션에서 처리한다.
    private Cancellation complete(Reservation booking, Long orderId, Long actor, Long owner,
                                  List<Quote> selected, String reason, String detail, String key) {
        LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);
        Cancellation row = new Cancellation();
        row.setCancellationNo(UUID.randomUUID().toString());
        if (orderId == null) row.setReservationId(booking.getReservationId());
        else row.setTransferOrderId(orderId);
        row.setRequestedBy(actor);
        row.setReasonCode(reason);
        row.setReasonDetail(detail);
        row.setIdempotencyKey(key);
        row.setStatus("COMPLETED");
        row.setCreatedAt(now);
        row.setUpdatedAt(now);
        row.setCompletedAt(now);
        cancellationRepository.save(row);
        long amount = 0;
        for (Quote q : selected) {
            Long itemId = Long.valueOf(q.reservationItemId());
            var item = items.findById(itemId).orElseThrow(this::notFound);
            var ticket = tickets.findByReservationItemId(itemId).orElseThrow(this::notFound);
            if (!owner.equals(ticket.getOwnerMemberId()) || !"VALID".equals(item.getStatus()))
                throw conflict("소유자가 변경되었거나 이미 취소되었습니다.");
            CancellationItem part = new CancellationItem();
            part.setCancellationId(row.getCancellationId());
            part.setReservationItemId(itemId);
            part.setRefundableBaseAmount(q.baseAmount());
            part.setCancelFeeAmount(q.fee());
            part.setCreatedAt(now);
            cancellationItemRepository.save(part);
            item.setStatus("CANCELLED");
            item.setUpdatedAt(now);
            ticket.setStatus("VOID");
            ticket.setUpdatedAt(now);
            codes.findByTicketIdAndStatus(ticket.getTicketId(), "ACTIVE").ifPresent(code -> {
                code.setStatus("REVOKED");
                code.setRevokedAt(now);
            });
            var seat = seats.findLockedBySessionSeatId(item.getSessionSeatId()).orElseThrow(this::notFound);
            if (!"SOLD".equals(seat.getStatus())) throw conflict("판매 좌석 상태를 확인해 주세요.");
            seat.setStatus("USER_REQUEST".equals(reason) ? "AVAILABLE" : "BLOCKED");
            seat.setUpdatedAt(now);
            amount += q.refundAmount();
        }
        if (amount > 0) {
            var approved = List.of("APPROVED");
            var payment = (orderId == null
                    ? payments.findByReservationIdAndStatusIn(booking.getReservationId(), approved)
                    : payments.findByTransferOrderIdAndStatusIn(orderId, approved))
                    .filter(p -> owner.equals(p.getPayerMemberId()))
                    .orElseThrow(() -> conflict("승인된 결제를 확인해 주세요."));
            entityManager.refresh(payment, LockModeType.PESSIMISTIC_WRITE);
            long reserved = refundRepository.findByPaymentId(payment.getPaymentId()).stream()
                    .filter(r -> !"FAILED".equals(r.getStatus())).mapToLong(Refund::getAmount).sum();
            if (!"APPROVED".equals(payment.getStatus()) || amount > payment.getAmount() - reserved)
                throw conflict("결제 잔액을 초과한 환불입니다.");
            Refund refund = new Refund();
            refund.setRefundNo(UUID.randomUUID().toString());
            refund.setIdempotencyKey("REFUND-" + row.getCancellationId());
            refund.setPaymentId(payment.getPaymentId());
            refund.setCancellationId(row.getCancellationId());
            refund.setAmount(amount);
            refund.setStatus("COMPLETED");
            refund.setCreatedAt(now);
            refund.setUpdatedAt(now);
            refund.setCompletedAt(now);
            refundRepository.save(refund);
        }
        notifications.create(owner, amount > 0 ? "REFUND" : "CANCELLATION", "티켓 취소 완료",
                "취소 " + selected.size() + "매 · 모의 환불 " + amount + "원 · 취소 번호 " + row.getCancellationNo());
        return row;
    }

    // 일정 변경 시 기존 회차를 종료하고 변경 회차는 별도로 등록한다.
    // 예매 당시 일정은 덮어쓰지 않는다. 미확정 승인 건은 중복 환불을 막기 위해 먼저 확인한다.
    @Transactional
    public int cancelSession(String loginId, Long sessionId, String reason, String detail) {
        var actor = memberRepository.findByLoginIdAndStatus(loginId, "ACTIVE")
                .filter(m -> "ADMIN".equals(m.getRole())).orElseThrow(this::notFound);
        if (!List.of("SCHEDULE_CHANGE", "PERFORMANCE_CANCELLED").contains(reason)
                || detail == null || detail.isBlank() || detail.length() > 300)
            throw conflict("변경 사유와 안내 문구를 확인해 주세요.");
        PerformanceSession session = sessions.findLockedBySessionId(sessionId).orElseThrow(this::notFound);
        if ("CANCELLED".equals(session.getStatus())) return 0;
        if (!session.getStartsAt().isAfter(LocalDateTime.now(ZoneOffset.UTC))) throw conflict("이미 시작된 회차입니다.");
        session.setStatus("CANCELLED");
        session.setUpdatedAt(LocalDateTime.now(ZoneOffset.UTC));
        int count = 0;
        var ids = reservationRepository.findBySessionIdIn(List.of(sessionId)).stream()
                .map(Reservation::getReservationId).sorted().toList();
        for (Long id : ids) {
            Reservation booking = reservationRepository.findLockedByReservationId(id).orElseThrow(this::notFound);
            entityManager.refresh(booking, LockModeType.PESSIMISTIC_WRITE);
            if ("PENDING".equals(booking.getStatus())) throw conflict("선점 또는 결제 대기 건이 있습니다. 만료 후 다시 확인해 주세요.");
            if (!List.of("CONFIRMED", "PARTIALLY_CANCELLED").contains(booking.getStatus())) continue;
            for (var item : items.findByReservationIdOrderBySessionSeatIdAsc(id)) {
                if (!"VALID".equals(item.getStatus())) continue;
                Ticket ticket = tickets.findByReservationItemId(item.getReservationItemId()).orElseThrow(this::notFound);
                entityManager.refresh(ticket, LockModeType.PESSIMISTIC_WRITE);
                if ("LOCKED".equals(ticket.getStatus())) cancelListing(ticket, actor.getMemberId(), reason);
                if (!"ACTIVE".equals(ticket.getStatus())) throw conflict("사용되었거나 상태 확인이 필요한 티켓이 있습니다.");
                Long owner = ticket.getOwnerMemberId();
                Long orderId = null;
                long amount = item.getFaceAmount() - item.getDiscountAmount() + item.getBookingFeeAmount();
                var events = transfers.findByTicketIdOrderByOccurredAtDescEventIdDesc(ticket.getTicketId());
                if (!events.isEmpty()) {
                    var last = orders.findById(events.getFirst().getTransferOrderId())
                            .filter(o -> owner.equals(o.getBuyerId()) && "COMPLETED".equals(o.getStatus()))
                            .orElseThrow(this::notFound);
                    orderId = last.getTransferOrderId();
                    amount = last.getSaleAmount() + last.getBuyerFeeAmount() + last.getReissueFeeAmount();
                } else if (!booking.getMemberId().equals(owner)) throw notFound();
                notifications.create(owner, "CANCELLATION",
                        "SCHEDULE_CHANGE".equals(reason) ? "공연 일정 변경 안내" : "공연 취소 안내",
                        "회차 " + sessionId + " · " + detail + " · 수수료 없이 자동 취소됩니다.");
                complete(booking, orderId, actor.getMemberId(), owner,
                        List.of(new Quote(item.getReservationItemId().toString(), amount, 0, amount)),
                        reason, detail, "SESSION-" + sessionId + "-" + ticket.getTicketId());
                count++;
            }
            updateBooking(booking);
        }
        return count;
    }

    private void cancelListing(Ticket ticket, Long actor, String reason) {
        var listing = listings.findByTicketIdAndStatusIn(ticket.getTicketId(), List.of("LOCKED", "OPEN"))
                .orElseThrow(this::notFound);
        entityManager.refresh(listing, LockModeType.PESSIMISTIC_WRITE);
        var now = LocalDateTime.now(ZoneOffset.UTC);
        var active = orders.findLockedByListingIdAndStatusIn(listing.getListingId(),
                List.of("PENDING_ACCEPTANCE", "PENDING_PAYMENT", "PAID"));
        if (active.isPresent()) {
            var order = active.get();
            if ("PAID".equals(order.getStatus()) || payments.findByTransferOrderIdAndStatusIn(
                    order.getTransferOrderId(), List.of("PENDING", "APPROVED")).isPresent())
                throw conflict("승인 여부를 확인해야 하는 양도 결제가 있습니다.");
            recordClosure(null, order.getTransferOrderId(), order.getStatus(), actor, reason, now);
            order.setStatus("CANCELLED");
            order.setUpdatedAt(now);
        }
        recordClosure(listing.getListingId(), null, listing.getStatus(), actor, reason, now);
        listing.setStatus("CANCELLED");
        listing.setUpdatedAt(now);
        ticket.setStatus("ACTIVE");
    }

    private void recordClosure(Long listingId, Long orderId, String from, Long actor, String reason, LocalDateTime now) {
        TransferStatusHistory event = new TransferStatusHistory();
        event.setListingId(listingId);
        event.setTransferOrderId(orderId);
        event.setFromStatus(from);
        event.setToStatus("CANCELLED");
        event.setReasonCode(reason);
        event.setOccurredAt(now);
        event.setActorId(actor);
        history.save(event);
    }
}
