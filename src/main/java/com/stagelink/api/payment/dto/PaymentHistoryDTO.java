package com.stagelink.api.payment.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

// payment_history 테이블의 결제 처리 이력을 반환한다.
// PaymentService에서 PaymentHistory Entity를 PaymentHistoryDTO로 변환한다.
// 결제 요청, 승인, 실패 및 취소에 따른 상태 변경 이력을 확인할 때 사용한다.
@Getter
@Setter
@NoArgsConstructor
public class PaymentHistoryDTO {

    private String eventId;
    private String paymentId;
    private String eventType;
    private String fromStatus;
    private String toStatus;
    private String resultCode;
    private String providerEventRef;
    private LocalDateTime occurredAt;
}