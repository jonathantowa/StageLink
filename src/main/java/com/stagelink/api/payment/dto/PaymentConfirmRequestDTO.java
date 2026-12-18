package com.stagelink.api.payment.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

// POST /api/payments/confirm 요청 데이터를 수신한다.
// 토스페이먼츠 결제 인증 성공 후 successUrl로 전달된 정보를 사용한다.
// PaymentService에서 기존 결제 주문번호, 결제금액 및 회원 소유권을 검증한다.
// 요청 데이터만으로 결제를 확정하지 않고 토스페이먼츠 승인 API를 호출한다.
@Getter
@Setter
@NoArgsConstructor
public class PaymentConfirmRequestDTO {

    // 토스페이먼츠에서 발급한 결제 식별자
    // 승인 사전 검증 후 payment.provider_transaction_id에 저장한다.
    @NotBlank(message = "결제 식별자는 필수입니다.")
    @Size(max = 200, message = "결제 식별자는 200자 이하여야 합니다.")
    private String paymentKey;

    // 토스페이먼츠 결제 주문번호
    // payment 테이블의 payment_no와 일치하는지 검증한다.
    @NotBlank(message = "결제 주문번호는 필수입니다.")
    @Pattern(regexp = "[A-Za-z0-9_\\-=]{6,40}", message = "올바른 결제 주문번호를 입력해주세요.")
    private String orderId;

    // 토스페이먼츠 결제 인증 과정에서 전달된 금액
    // payment.amount 및 서버에서 다시 계산한 예매금액과 비교한다.
    @NotNull(message = "결제금액은 필수입니다.")
    @Positive(message = "결제금액은 0원보다 커야 합니다.")
    private Long amount;
}