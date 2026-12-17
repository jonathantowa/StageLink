package com.stagelink.api.reservation.controller;

import com.stagelink.api.reservation.dto.CaptchaStatusDTO;
import com.stagelink.api.reservation.dto.CaptchaVerifyRequestDTO;
import com.stagelink.api.reservation.service.CaptchaService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

// 공연 회차별 CAPTCHA 이미지 발급, 새로고침, 검증 및 인증 상태 조회 요청을 처리한다.
// 모든 API는 Spring Security 로그인 인증을 필요로 한다.
@RestController
@RequestMapping("/api/reservations/sessions/{sessionId}/captcha")
@RequiredArgsConstructor
public class CaptchaRestController {

    private final CaptchaService captchaService;

    // ==================================================
    // 1. CAPTCHA 이미지 최초 발급
    // ==================================================

    // POST /api/reservations/sessions/{sessionId}/captcha/image
    // 해당 회원과 회차의 CAPTCHA 이미지를 PNG 형식으로 반환한다.
    // 이미지 식별자는 응답 헤더에 포함하며 정답은 반환하지 않는다.
    @PostMapping(value = "/image", produces = MediaType.IMAGE_PNG_VALUE)
    public ResponseEntity<byte[]> issueCaptcha(@PathVariable Long sessionId,
                                               Principal principal,
                                               HttpSession httpSession) {

        return toImageResponse(captchaService.issueCaptcha(sessionId, principal, httpSession));
    }

    // ==================================================
    // 2. CAPTCHA 이미지 새로고침
    // ==================================================

    // POST /api/reservations/sessions/{sessionId}/captcha/refresh
    // 기존 정답을 폐기하고 새로운 이미지와 식별자를 발급한다.
    // 이미지 새로고침으로 기존 검증 실패 횟수를 초기화할 수 없다.
    @PostMapping(value = "/refresh", produces = MediaType.IMAGE_PNG_VALUE)
    public ResponseEntity<byte[]> refreshCaptcha(@PathVariable Long sessionId,
                                                 Principal principal,
                                                 HttpSession httpSession) {

        return toImageResponse(captchaService.issueCaptcha(sessionId, principal, httpSession));
    }

    // ==================================================
    // 3. CAPTCHA 정답 검증
    // ==================================================

    // POST /api/reservations/sessions/{sessionId}/captcha/verify
    // 이미지 식별자와 회원이 입력한 정답을 서버 세션 정보와 비교한다.
    // 인증 성공 시 해당 회원 및 회차의 인증 상태를 반환한다.
    @PostMapping("/verify")
    public ResponseEntity<CaptchaStatusDTO> verifyCaptcha(@PathVariable Long sessionId,
                                                          @Valid @RequestBody CaptchaVerifyRequestDTO request,
                                                          Principal principal,
                                                          HttpSession httpSession) {

        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(captchaService.verifyCaptcha(sessionId, request, principal, httpSession));
    }

    // ==================================================
    // 4. CAPTCHA 인증 상태 조회
    // ==================================================

    // GET /api/reservations/sessions/{sessionId}/captcha/status
    // 좌석 선택 화면 진입 및 새로고침 시 인증 상태를 확인한다.
    @GetMapping("/status")
    public ResponseEntity<CaptchaStatusDTO> selectCaptchaStatus(@PathVariable Long sessionId,
                                                                Principal principal,
                                                                HttpSession httpSession) {

        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(captchaService.selectCaptchaStatus(sessionId, principal, httpSession));
    }

    // ==================================================
    // 5. CAPTCHA 이미지 응답 생성
    // ==================================================

    // 이미지 캐시를 금지하여 이전 보안문자 이미지가 재사용되지 않도록 한다.
    // X-Captcha-Id 헤더를 통해 React에 현재 이미지 식별자를 전달한다.
    private ResponseEntity<byte[]> toImageResponse(CaptchaService.CaptchaImage captchaImage) {

        return ResponseEntity.ok()
                .contentType(MediaType.IMAGE_PNG)
                .cacheControl(CacheControl.noStore())
                .header("X-Captcha-Id", captchaImage.challengeId())
                .header("Pragma", "no-cache")
                .body(captchaImage.image());
    }
}