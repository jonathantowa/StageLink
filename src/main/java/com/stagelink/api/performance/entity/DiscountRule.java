package com.stagelink.api.performance.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "discount_rule")
@Getter
@Setter
@NoArgsConstructor
public class DiscountRule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "discount_id")
    private Long discountId;

    @Column(name = "performance_id", nullable = false)
    private Long performanceId;

    @Column(name = "session_id")
    private Long sessionId;

    @Column(name = "discount_code", nullable = false, length = 30)
    private String discountCode;

    @Column(name = "proof_required", nullable = false, length = 1)
    private String proofRequired;

    @Column(name = "max_quantity", nullable = false)
    private Integer maxQuantity;

    @Column(name = "discount_name", nullable = false, length = 100)
    private String discountName;

    // 할인 유형: RATE(정률 할인), FIXED(정액 할인)
    @Column(name = "discount_type", nullable = false, length = 30)
    private String discountType;

    // RATE 유형에서 사용하는 할인율(0 초과, 100 이하)
    // 소수점 정밀도를 유지하기 위해 BigDecimal을 사용하며 FIXED 유형에서는 NULL이다.
    @Column(name = "rate_pct", precision = 5, scale = 2)
    private BigDecimal ratePct;

    // FIXED 유형에서 사용하는 원화 정수 할인금액
    // RATE 유형에서는 NULL이며 할인율과 할인금액의 동시 입력은 DB 제약조건으로 방지한다.
    @Column(name = "fixed_amount")
    private Long fixedAmount;

    // 할인 정책의 적용 시작 및 종료 시각을 UTC 기준으로 관리한다.
    @Column(name = "valid_from", nullable = false)
    private LocalDateTime validFrom;

    @Column(name = "valid_until", nullable = false)
    private LocalDateTime validUntil;

    // ACTIVE 상태이면서 유효기간 내에 있는 할인 정책만 적용할 수 있다.
    @Column(name = "status", nullable = false, length = 30)
    private String status;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
