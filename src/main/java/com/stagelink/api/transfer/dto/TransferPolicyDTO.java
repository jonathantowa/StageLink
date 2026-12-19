package com.stagelink.api.transfer.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;

// 공연별 공식 티켓 양도 정책을 전달하는 DTO.
// 양도 허용 여부, 허용 기간, 최대 양도 횟수 및 수수료 정보를 제공한다.
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TransferPolicyDTO {

    // 양도 정책 및 공연 식별자
    private String policyId;
    private String performanceId;
    private Integer policyVersion;

    // 무료, 유료, 지정 양도 허용 여부
    private String allowFree;
    private String allowPaid;
    private String allowDesignated;

    // 최대 양도 완료 횟수
    private Integer maxTransferCount;

    // 양도 가능 기간
    private Instant opensAt;
    private Instant closesAt;

    // 양도 관련 수수료 정책
    private Long reissueFeeAmount;
    private Long buyerFeeAmount;
    private BigDecimal buyerFeeRatePct;
    private Long sellerFeeAmount;

    // 정책 상태 및 관리 시각
    private String status;
    private Instant createdAt;
    private Instant updatedAt;
}