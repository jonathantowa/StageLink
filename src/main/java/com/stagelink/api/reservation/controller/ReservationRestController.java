package com.stagelink.api.reservation.controller;

import com.stagelink.api.reservation.dto.SessionSeatDTO;
import com.stagelink.api.reservation.service.ReservationService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// 회차별 판매 좌석 조회 및 예매 관련 REST API 요청을 처리한다.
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
}