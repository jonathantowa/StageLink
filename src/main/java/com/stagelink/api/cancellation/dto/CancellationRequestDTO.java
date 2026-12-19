package com.stagelink.api.cancellation.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.util.List;

// 예매자가 전체 또는 일부 티켓의 취소를 요청한다.
// 예매 번호는 요청 경로에서, 요청 회원은 로그인 정보에서 확인한다.
// 수수료와 환불액은 서버에서 예매 상세별로 계산한다.
@Getter
@Setter
@NoArgsConstructor
public class CancellationRequestDTO {

    // 중복 선택을 확인할 수 있도록 요청 순서와 원소를 그대로 유지한다.
    @NotEmpty(message = "취소할 티켓을 선택해 주세요.")
    private List<@NotBlank @Pattern(regexp = "[1-9][0-9]{0,17}") String> reservationItemIds;

    // 회원 요청에서 공연 취소나 관리자 취소 사유를 지정할 수 없다.
    @NotBlank
    @Pattern(regexp = "USER_REQUEST", message = "예매 취소 사유가 올바르지 않습니다.")
    private String reasonCode;

    @Size(max = 500)
    private String reasonDetail;

    // 미리보기 이후 수수료 구간이 바뀌었는지 확인한다. 실제 금액은 서버가 다시 계산한다.
    @jakarta.validation.constraints.PositiveOrZero
    private Long expectedRefundAmount;

    @NotBlank(message = "취소 요청 식별자가 필요합니다.")
    @Size(max = 100)
    private String idempotencyKey;
}
