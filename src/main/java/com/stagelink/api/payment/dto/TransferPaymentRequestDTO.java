package com.stagelink.api.payment.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

// 공식 티켓 양도 주문의 결제 요청 데이터를 전달한다.
//
// 기존 transfer_order 테이블에 생성된
// PENDING_PAYMENT 주문을 대상으로 결제를 요청한다.
//
// 구매자 정보는 로그인 세션에서 확인하며,
// 실제 결제금액은 양도 주문에 저장된 금액을 사용한다.
//
// 무료 양도는 결제 요청 대상에 포함하지 않는다.
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TransferPaymentRequestDTO {

    // transfer_order.transfer_order_id
    // 공개 양도 구매 신청 또는 지정 양도 수락 결과에서
    // 반환받은 실제 양도 주문 식별자를 사용한다.
    @NotBlank(message = "양도 주문 ID는 필수입니다.")
    @Pattern(
            regexp = "[1-9][0-9]{0,17}",
            message = "올바른 양도 주문 ID를 입력해주세요."
    )
    private String transferOrderId;

    // 기존 예매 결제와 동일하게
    // 가상계좌를 제외한 즉시결제 수단을 사용한다.
    @NotBlank(message = "결제수단은 필수입니다.")
    @Pattern(
            regexp = "CARD|ACCOUNT_TRANSFER|MOBILE|CULTURE_GIFT_CERTIFICATE|BOOK_GIFT_CERTIFICATE|GAME_GIFT_CERTIFICATE",
            message = "지원하지 않는 결제수단입니다."
    )
    private String paymentMethod;

    // 구매자가 선택한 결제수단과 최종 금액을 확인했는지 검증한다.
    private Boolean paymentAgreed;
    private Long confirmedAmount;
    private String termsVersion;

    // payment.idempotency_key
    //
    // 동일 결제 요청의 재전송에는 기존 키를 사용한다.
    // 새로운 결제 시도에서는 새로운 키를 사용한다.
    @NotBlank(message = "멱등성 키는 필수입니다.")
    @Size(
            max = 100,
            message = "멱등성 키는 100자 이하여야 합니다."
    )
    private String idempotencyKey;

    // 주최 측 취소 및 일정 변경 시 자동 환불 조건 확인
    @jakarta.validation.constraints.NotNull
    @jakarta.validation.constraints.AssertTrue(message = "공연 취소 및 일정 변경 시 자동 환불 조건을 확인해 주세요.")
    private Boolean scheduleAgreed;
}
