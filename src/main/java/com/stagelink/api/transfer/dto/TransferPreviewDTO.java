package com.stagelink.api.transfer.dto;

import com.stagelink.api.cancellation.dto.CancellationFeeRuleDTO;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.Instant;
import java.util.List;

// 양도 매물 등록 전 필요한 정책 및 예상 금액을 전달하는 DTO.
// 현재 예상 환불금액, 다음 수수료 변경 시각 및 권장 양도 마감
// 시각을 제공하여 판매자가 직접 양도 여부를 결정하도록 지원한다.
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TransferPreviewDTO {

    // 양도 대상 티켓
    private String ticketId;

    // 공연 시작 시각
    private Instant startsAt;

    // 현재 적용되는 양도 정책
    private TransferPolicyDTO transferPolicy;

    // 현재 소유자의 실제 티켓 취득금액
    private Long acquisitionAmount;

    // 양도 가능 최대 판매금액
    private Long priceCapAmount;

    // 현재까지 완료된 양도 횟수
    private Integer completedTransferCount;

    // 현재 양도 가능 여부
    private Boolean transferable;

    // 양도가 불가능한 경우 안내 사유
    private String unavailableReason;

    // 정책 및 공연 시작 시각을 고려한 최종 양도 마감
    private Instant latestExpiresAt;

    // 현재 예매 취소 가능 여부
    private Boolean cancellable;

    // 회차별 예매 취소 가능 마감 시각
    private Instant cancelClosesAt;

    // 환불 계산 대상 금액
    private Long refundableBaseAmount;

    // 현재 적용되는 취소 수수료 규칙
    private CancellationFeeRuleDTO currentFeeRule;

    // 현재 취소 수수료 및 예상 환불금액
    private Long currentCancelFeeAmount;
    private Long currentRefundAmount;

    // 다음 취소 수수료 규칙 및 적용 시각
    private CancellationFeeRuleDTO nextFeeRule;
    private Instant nextFeeStartsAt;

    // 다음 구간 취소 수수료 및 예상 환불금액
    private Long nextCancelFeeAmount;
    private Long nextRefundAmount;

    // 다음 수수료 변경 전 권장 양도 마감 시각
    private Instant recommendedExpiresAt;

    // 해당 예매에 적용되는 전체 취소 수수료 규칙
    private List<CancellationFeeRuleDTO> cancellationFeeRules;
}