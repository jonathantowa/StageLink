package com.stagelink.api.payment.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

// payment 테이블의 결제 정보를 React에 반환한다.
// PaymentService에서 Payment Entity를 PaymentDTO로 변환한다.
// DB의 숫자형 식별자는 JSON 문자열로 반환한다.
// 결제 요청 및 승인 결과, 결제 상세 조회에서 공통으로 사용한다.
@Getter
@Setter
@NoArgsConstructor
public class PaymentDTO {

    private String paymentId;
    private String paymentNo;
    private String reservationId;
    private String transferOrderId;
    private String payerMemberId;
    private String paymentMethod;
    private Long amount;
    private String status;
    private String idempotencyKey;
    private String failureCode;
    private LocalDateTime approvedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // 토스페이먼츠 결제창 호출에 필요한 추가 정보
    // orderId는 payment 테이블의 payment_no를 사용한다.
    private String orderId;
    private String orderName;
    private String successUrl;
    private String failUrl;
}