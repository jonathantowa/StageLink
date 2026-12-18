package com.stagelink.api.payment.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import java.time.OffsetDateTime;

// 토스페이먼츠 결제 승인 및 결제 조회 API의 응답을 매핑한다.
// PaymentService에서 RestClient를 통해 수신한 외부 결제 정보를 검증한다.
// 결제 승인 및 복구에 필요한 필드만 선언하고 나머지 응답 필드는 무시한다.
// 카드번호 및 기타 결제수단 상세정보는 별도로 매핑하거나 저장하지 않는다.
@JsonIgnoreProperties(ignoreUnknown = true)
@Getter
@Setter
@NoArgsConstructor
public class TossPaymentResponseDTO {

    // 토스페이먼츠 결제 객체의 API 버전
    private String version;

    // payment.provider_transaction_id와 비교할 외부 결제 식별자
    private String paymentKey;

    // payment.payment_no와 비교할 외부 결제 주문번호
    private String orderId;

    // 토스페이먼츠 결제 상태
    // DONE, ABORTED, EXPIRED, IN_PROGRESS 등의 상태를 확인한다.
    private String status;

    // payment.amount와 비교할 외부 결제금액
    private Long totalAmount;

    // 현재 취소할 수 있는 결제 잔액
    // 내부 예매 확정이 불가능한 경우 기술적 보상 취소에 활용한다.
    private Long balanceAmount;

    // 결제 통화
    // 이번 회차에서는 대한민국 원화인 KRW만 허용한다.
    private String currency;

    // 토스페이먼츠에서 반환하는 실제 결제수단
    private String method;

    // 간편결제에 등록된 카드의 실제 결제금액
    private CardInfo card;

    // 간편결제의 계좌·머니 및 포인트 사용금액
    private EasyPayInfo easyPay;

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record CardInfo(Long amount) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record EasyPayInfo(Long amount, Long discountAmount) {}

    // 토스페이먼츠 결제 요청 시각
    private OffsetDateTime requestedAt;

    // 토스페이먼츠 결제 승인 시각
    // UTC 기준 LocalDateTime으로 변환하여 payment.approved_at에 저장한다.
    private OffsetDateTime approvedAt;
}