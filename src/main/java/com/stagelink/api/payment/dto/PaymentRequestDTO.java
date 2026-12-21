package com.stagelink.api.payment.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

// POST /api/payments/request 요청 데이터를 수신한다.
// 기존 PENDING 예매 주문을 사용하여 새로운 결제 요청 정보를 생성한다.
// 결제금액과 결제 주문번호는 서버에서 결정하므로 요청 데이터에 포함하지 않는다.
@Getter
@Setter
@NoArgsConstructor
public class PaymentRequestDTO {

    // reservation 테이블의 reservation_id
    // 기존 좌석 선점 응답에서 반환한 실제 예매 주문 ID를 사용한다.
    @NotBlank(message = "예매 주문 ID는 필수입니다.")
    @Pattern(regexp = "[1-9][0-9]{0,17}", message = "올바른 예매 주문 ID를 입력해주세요.")
    private String reservationId;

    // 예매 상세 번호별로 선택한 할인 정책 번호만 전달한다.
    @Size(max = 2)
    private java.util.Map<@Pattern(regexp = "[1-9][0-9]{0,17}") String,
            @NotBlank @Pattern(regexp = "[1-9][0-9]{0,17}") String> discounts;

    // 가상계좌를 제외한 즉시결제 수단의 요청 코드를 검증한다.
    @NotBlank(message = "결제수단은 필수입니다.")
    @Pattern(regexp = "CARD|ACCOUNT_TRANSFER|MOBILE|CULTURE_GIFT_CERTIFICATE|BOOK_GIFT_CERTIFICATE|GAME_GIFT_CERTIFICATE",
            message = "지원하지 않는 결제수단입니다.")
    private String paymentMethod;

    // payment 테이블의 idempotency_key
    // 동일 결제 요청을 재전송할 때는 기존 키를 사용한다.
    // 새로운 결제 시도에서는 새로운 키를 사용한다.
    @NotBlank(message = "멱등성 키는 필수입니다.")
    @Size(max = 100, message = "멱등성 키는 100자 이하여야 합니다.")
    private String idempotencyKey;

    // 주최 측 취소 및 일정 변경 시 자동 환불 조건 확인
    @jakarta.validation.constraints.NotNull
    @jakarta.validation.constraints.AssertTrue(message = "공연 취소 및 일정 변경 시 자동 환불 조건을 확인해 주세요.")
    private Boolean scheduleAgreed;
}
