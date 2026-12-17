package com.stagelink.api.reservation.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// 좌석 예매 CAPTCHA 정답 검증 요청 데이터를 전달한다.
// 실제 정답은 서버 세션에서만 관리하며 응답 DTO에는 포함하지 않는다.
@Getter
@Setter
@NoArgsConstructor
public class CaptchaVerifyRequestDTO {

    // 이미지 발급 시 서버가 생성한 보안문자 식별자
    // 이전 이미지 또는 다른 이미지에 대한 정답 제출을 방지한다.
    @NotBlank
    @Pattern(regexp = "[0-9a-fA-F-]{36}")
    private String challengeId;

    // 회원이 CAPTCHA 이미지에서 확인하여 입력한 영문 대문자 5자리
    @NotBlank
    @Pattern(regexp = "[A-Z]{5}", message = "영문 대문자 5자리를 입력해주세요.")
    private String answer;
}