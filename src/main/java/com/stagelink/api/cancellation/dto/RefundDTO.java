package com.stagelink.api.cancellation.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.Instant;

// 결제별 환불 조회 결과를 전달한다.
// 식별자는 문자열로, 일시는 UTC 기준으로 전달한다.
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RefundDTO {

    private String refundId;
    private String refundNo;
    private String cancellationId;
    private String paymentId;
    private Long amount;
    // REQUESTED: 요청, PROCESSING: 처리 중, COMPLETED: 완료, FAILED: 실패
    private String status;
    private String failureCode;
    private Instant completedAt;
    private Instant createdAt;
    private Instant updatedAt;
}
