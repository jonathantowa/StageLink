package com.stagelink.api.transfer.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// 공개 양도 매물의 구매 신청 데이터를 전달한다.
//
// 구매자 식별자는 로그인 세션에서 확인한다.
// 양도 금액 및 구매자 수수료는 서버에서 계산하므로
// 클라이언트가 전달한 금액을 사용하지 않는다.
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TransferPurchaseRequestDTO {

    // 구매할 공개 양도 매물의 식별자.
    @NotBlank
    @Pattern(regexp = "[1-9][0-9]{0,17}")
    private String listingId;

    // 동일 구매 요청의 중복 주문 생성을 방지하는 멱등성 키.
    // 동일 요청을 재전송할 때는 기존 키를 재사용한다.
    @NotBlank
    @Size(max = 100)
    private String idempotencyKey;

    // 화면에서 실제로 확인한 약관 버전을 서버 기준과 대조한다.
    private Boolean agreed;
    private java.util.Set<String> agreedItems;
    private String termsVersion;
}
