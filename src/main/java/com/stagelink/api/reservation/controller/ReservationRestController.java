package com.stagelink.api.reservation.controller;

import com.stagelink.api.reservation.dto.SessionSeatDTO;
import com.stagelink.api.reservation.dto.SeatHoldRequestDTO;
import com.stagelink.api.reservation.dto.ReservationDTO;
import com.stagelink.api.reservation.service.ReservationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

// 회차별 판매 좌석 조회 및 예매 관련 REST API 요청을 처리한다.
// 요청 데이터 검증과 로그인 회원 정보 전달을 담당한다.
// 실제 좌석 선점, 동시성 제어 및 트랜잭션 처리는 ReservationService에 위임한다.
@RestController
@RequestMapping("/api/reservations")
@RequiredArgsConstructor
public class ReservationRestController {

    private final ReservationService reservationService;


    // ==================================================
    // 1. 회차별 판매 좌석 조회
    // ==================================================

    // 회차별 판매 좌석 및 예매 가능 여부 조회
    // GET /api/reservations/sessions/{sessionId}/seats
    // ReservationService.selectSessionSeatList()를 호출하여 좌석 위치, 등급, 가격 및 판매 상태를 반환한다.
    // 연동 대상 화면: 예매 좌석 선택 페이지(ReservationSeat.jsx)
    @GetMapping("/sessions/{sessionId}/seats")
    public List<SessionSeatDTO> selectSessionSeatList(@PathVariable Long sessionId) {
        return reservationService.selectSessionSeatList(sessionId);
    }


    // ==================================================
    // 2. 좌석 선점 및 예매 주문 생성
    // ==================================================

    // 회원이 선택한 회차별 판매 좌석을 선점하고 결제 대기 상태의 예매 주문을 생성한다.
    // POST /api/reservations/sessions/{sessionId}/hold
    // sessionId: performance_session 테이블의 session_id
    // sessionSeatIds: session_seat 테이블의 session_seat_id 문자열 목록
    // idempotencyKey: 동일 요청의 중복 예매 주문 생성을 방지하기 위한 멱등성 키
    // @Valid를 이용하여 요청 DTO의 필수 입력값, 수량 및 형식을 검증한다.
    // Principal을 이용하여 Spring Security에서 인증한 로그인 회원 정보를 전달한다.
    // 요청 데이터로 회원 ID를 받지 않으므로 다른 회원 명의의 임의 예매 요청을 방지한다.
    // ReservationService.holdSeats()에서 비관적 잠금 및 트랜잭션을 적용한다.
    // 선점 성공 시 예매 주문, 좌석별 상세 정보 및 선점 만료 시각을 반환한다.
    // 연동 대상 화면: 예매 좌석 선택 페이지(ReservationSeat.jsx)
    @PostMapping("/sessions/{sessionId}/hold")
    public ReservationDTO holdSeats(@PathVariable Long sessionId,
                                    @Valid @RequestBody SeatHoldRequestDTO request,
                                    Principal principal) {
        return reservationService.holdSeats(sessionId, request, principal);
    }
}

