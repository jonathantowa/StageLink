package com.stagelink.api.cancellation.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

// cancellation_fee_rule 테이블의 기간별 취소 수수료 규칙을 관리한다.
// 공연일까지 남은 일수에 따라 정률 또는 정액 수수료를 적용한다.
// 양도 등록 시 예상 환불금액과 권장 양도 마감 시각 계산에 사용한다.
// 실제 예매 취소 및 환불 처리에서도 동일한 규칙을 사용한다.
@Entity
@Table(name = "cancellation_fee_rule")
@Getter
@Setter
@NoArgsConstructor
public class CancellationFeeRule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "rule_id")
    private Long ruleId;

    // cancellation_policy 테이블의 취소 정책 ID
    @Column(name = "policy_id", nullable = false)
    private Long policyId;

    // 수수료 적용 구간의 최소 잔여 일수
    @Column(name = "days_before_min", nullable = false)
    private Integer daysBeforeMin;

    // 수수료 적용 구간의 최대 잔여 일수
    // NULL인 경우 최대 일수 제한이 없는 구간이다.
    @Column(name = "days_before_max")
    private Integer daysBeforeMax;

    // RATE: 정률 수수료
    // FIXED: 정액 수수료
    @Column(name = "fee_type", nullable = false, length = 30)
    private String feeType;

    // 정률 취소 수수료율(%)
    // 정액 수수료 규칙인 경우 NULL을 저장한다.
    @Column(name = "fee_rate_pct", precision = 5, scale = 2)
    private BigDecimal feeRatePct;

    // 정액 취소 수수료 금액
    // 정률 수수료 규칙인 경우 NULL을 저장한다.
    @Column(name = "fee_fixed_amount")
    private Long feeFixedAmount;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}