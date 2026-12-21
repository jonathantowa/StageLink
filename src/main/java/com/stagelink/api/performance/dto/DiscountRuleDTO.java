package com.stagelink.api.performance.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
public class DiscountRuleDTO {

    private String discountId;
    private String performanceId;
    private String sessionId;
    private String discountCode;
    private boolean proofRequired;
    private Integer maxQuantity;
    private String discountName;

    // RATE(정률 할인), FIXED(정액 할인)
    private String discountType;

    // RATE 유형에서 사용하는 할인율이며 FIXED 유형에서는 null을 반환한다.
    private BigDecimal ratePct;

    // FIXED 유형에서 사용하는 할인금액이며 RATE 유형에서는 null을 반환한다.
    private Long fixedAmount;

    // 할인 적용 기간을 UTC ISO 8601 문자열로 전달한다.
    private String validFrom;
    private String validUntil;

    private String status;
}
