package com.stagelink.api.cancellation.service;

import com.stagelink.api.cancellation.dto.CancellationFeeRuleDTO;
import com.stagelink.api.cancellation.entity.CancellationFeeRule;
import com.stagelink.api.cancellation.entity.CancellationPolicy;
import com.stagelink.api.cancellation.repository.CancellationFeeRuleRepository;
import com.stagelink.api.cancellation.repository.CancellationPolicyRepository;
import com.stagelink.api.transfer.dto.TransferPreviewDTO;

import lombok.RequiredArgsConstructor;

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
//
// 21회차에서는 예상 환불금액과 권장 양도 마감 시각만 계산한다.
// 실제 예매 취소, 결제 취소 및 환불은 24회차에서 구현한다.
//
// 자동 환불은 수행하지 않는다.
@Service
@RequiredArgsConstructor
public class CancellationService {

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
}