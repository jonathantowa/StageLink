package com.stagelink.api.reservation.controller;

import com.stagelink.api.reservation.dto.ReservationDTO;
import com.stagelink.api.reservation.dto.SeatHoldRequestDTO;
import com.stagelink.api.reservation.dto.SessionSeatDTO;
import com.stagelink.api.reservation.service.CaptchaService;
import com.stagelink.api.reservation.service.ReservationService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

// 회차별 판매 좌석 조회 및 예매 관련 REST API 요청을 처리한다.
// 실시간 좌석 조회와 좌석 선점은 해당 회차의 CAPTCHA 인증 이후에만 허용한다.
@RestController
@RequestMapping("/api/reservations")
@RequiredArgsConstructor
public class ReservationRestController {

    private final ReservationService reservationService;
    private final CaptchaService captchaService;

    // ==================================================
    // 1. 회차별 판매 좌석 조회
    // ==================================================

    // GET /api/reservations/sessions/{sessionId}/seats
    // 로그인 회원의 해당 회차 CAPTCHA 인증 상태를 먼저 검증한다.
    // ReservationService.selectSessionSeatList()를 호출하여 좌석 위치, 등급, 가격 및 판매 상태를 반환한다.
    // 연동 대상 화면: 예매 좌석 선택 페이지(ReservationSeat.jsx)
    @GetMapping("/sessions/{sessionId}/seats")
    public ResponseEntity<List<SessionSeatDTO>> selectSessionSeatList(@PathVariable Long sessionId,
                                                                      Principal principal,
                                                                      HttpSession httpSession) {

        captchaService.validateVerified(sessionId, principal, httpSession);

        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(reservationService.selectSessionSeatList(sessionId));
    }

    // ==================================================
    // 2. 회차별 판매 좌석 선점
    // ==================================================

    // POST /api/reservations/sessions/{sessionId}/hold
    // 해당 회원과 회차의 CAPTCHA 인증 여부를 확인한 후 좌석 선점을 요청한다.
    // ReservationService.holdSeats()의 멱등성, 비관적 잠금 및 트랜잭션 구조는 유지한다.
    @PostMapping("/sessions/{sessionId}/hold")
    public ResponseEntity<ReservationDTO> holdSeats(@PathVariable Long sessionId,
                                                    @Valid @RequestBody SeatHoldRequestDTO request,
                                                    Principal principal,
                                                    HttpSession httpSession) {

        captchaService.validateVerified(sessionId, principal, httpSession);

        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(reservationService.holdSeats(sessionId, request, principal));
    }
}