package com.stagelink.api.cancellation.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.Instant;

// 티켓별 취소 상세 조회 결과를 전달한다.
// 식별자는 문자열로, 일시는 UTC 기준으로 전달한다.
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CancellationItemDTO {

    private String cancellationItemId;
    private String cancellationId;
    private String reservationItemId;
    // 취소 수수료를 차감하기 전 환불 기준 금액
    private Long refundableBaseAmount;
    // 해당 예매 상세에 적용한 취소 수수료
    private Long cancelFeeAmount;
    private Instant createdAt;
}
