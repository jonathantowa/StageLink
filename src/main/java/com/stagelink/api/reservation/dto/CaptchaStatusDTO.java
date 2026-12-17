package com.stagelink.api.reservation.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// 회원별 공연 회차 CAPTCHA 인증 상태를 반환한다.
// 보안문자 정답 및 서버 세션 식별자는 반환하지 않는다.
@Getter
@Setter
@NoArgsConstructor
public class CaptchaStatusDTO {

    private String sessionId;
    private boolean verified;
    private boolean challengeIssued;
    private boolean blocked;
    private int remainingAttempts;
    private long challengeRemainingSeconds;
    private long verificationRemainingSeconds;
    private long retryAfterSeconds;
}