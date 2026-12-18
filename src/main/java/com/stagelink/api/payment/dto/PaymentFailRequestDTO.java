package com.stagelink.api.payment.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

// POST /api/payments/fail 요청 데이터를 수신한다.
// 토스페이먼츠 결제 인증 실패 후 failUrl로 전달된 정보를 사용한다.
// 클라이언트의 실패 통지만으로 승인 진행 중인 결제를 FAILED로 변경하지 않는다.
@Getter
@Setter
@NoArgsConstructor
public class PaymentFailRequestDTO {

    // payment 테이블의 payment_no에 해당하는 결제 주문번호
    // PAY_PROCESS_CANCELED 등 일부 실패 상황에서는 전달되지 않을 수 있다.
    @Size(max = 40, message = "결제 주문번호는 40자 이하여야 합니다.")
    private String orderId;

    // 토스페이먼츠에서 전달한 결제 실패 코드
    // PaymentService에서 검증한 후 필요한 경우 payment.failure_code에 저장한다.
    @NotBlank(message = "결제 실패 코드는 필수입니다.")
    @Size(max = 50, message = "결제 실패 코드는 50자 이하여야 합니다.")
    private String code;
}