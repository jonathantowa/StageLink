package com.stagelink.api.cancellation.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.Instant;

// 예매 및 양도 주문 취소 조회 결과를 전달한다.
// 식별자는 문자열로, 일시는 UTC 기준으로 전달한다.
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CancellationDTO {

    private String cancellationId;
    private String cancellationNo;
    private String reservationId;
    private String transferOrderId;
    private String requestedBy;
    private String reasonCode;
    private String reasonDetail;
    // REQUESTED: 요청, COMPLETED: 완료, REJECTED: 거절, FAILED: 실패
    private String status;
    private Instant completedAt;
    private Instant createdAt;
    private Instant updatedAt;
}
