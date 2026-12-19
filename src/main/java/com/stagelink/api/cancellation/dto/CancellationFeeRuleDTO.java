package com.stagelink.api.cancellation.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;

// 공연일까지 남은 일수에 따른 취소 수수료 규칙을 전달하는 DTO.
// 양도 등록 시 예상 환불액 안내 및 실제 예매 취소 업무에 사용한다.
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CancellationFeeRuleDTO {

    // 취소 수수료 규칙 및 취소 정책 식별자
    private String ruleId;
    private String policyId;

    // 수수료 적용 잔여 일수 구간
    private Integer daysBeforeMin;
    private Integer daysBeforeMax;

    // RATE: 정률, FIXED: 정액
    private String feeType;

    // 정률 취소 수수료율
    private BigDecimal feeRatePct;

    // 정액 취소 수수료 금액
    private Long feeFixedAmount;

    private Instant createdAt;
    private Instant updatedAt;
}