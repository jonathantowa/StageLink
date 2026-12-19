package com.stagelink.api.transfer.dto;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.Instant;

// 공개 및 지정 양도 매물 등록 요청을 처리하는 DTO.
// 판매자가 직접 입력할 수 있는 항목만 요청 데이터로 받는다.
// 판매자, 양도 정책, 가격 상한 및 수수료는 서버에서 결정한다.
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TransferListingRequestDTO {

    // 양도할 티켓 ID
    @NotBlank(message = "양도할 티켓을 선택해 주세요.")
    @Pattern(
            regexp = "[1-9][0-9]{0,17}",
            message = "올바른 티켓 ID를 입력해 주세요."
    )
    private String ticketId;

    // PUBLIC: 공개 양도
    // DESIGNATED: 지정 양도
    @NotBlank(message = "양도 유형을 선택해 주세요.")
    @Pattern(
            regexp = "PUBLIC|DESIGNATED",
            message = "올바른 양도 유형을 선택해 주세요."
    )
    private String matchingType;

    // 지정 양도 대상 회원의 로그인 아이디
    // 공개 양도인 경우 NULL
    @Size(
            max = 50,
            message = "회원 아이디는 50자 이하여야 합니다."
    )
    private String designatedLoginId;

    // 판매자가 지정한 양도 판매금액
    // 무료 양도는 0원으로 요청한다.
    @NotNull(message = "양도 판매금액을 입력해 주세요.")
    @Min(value = 0, message = "양도 판매금액은 0원 이상이어야 합니다.")
    @Max(
            value = 999999999999L,
            message = "양도 판매금액이 허용 범위를 초과했습니다."
    )
    private Long askingPrice;

    // 판매자가 지정한 양도 마감 시각
    @NotNull(message = "양도 마감 시각을 선택해 주세요.")
    @Future(message = "양도 마감 시각은 현재 시각 이후여야 합니다.")
    private Instant expiresAt;

    // 화면에서 실제로 확인한 약관 버전을 서버 기준과 대조한다.
    private Boolean agreed;
    private java.util.Set<String> agreedItems;
    private String termsVersion;
}
