package com.stagelink.api.reservation.repository;

import com.stagelink.api.reservation.entity.SessionSeat;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SessionSeatRepository extends JpaRepository<SessionSeat, Long> {

    // 회차별 전체 판매 좌석 및 상태 조회
    // 사용 기능: ReservationService.selectSessionSeatList()
    // session_seat 테이블에서 session_id가 일치하는 좌석을 session_seat_id 오름차순으로 조회한다.
    // 좌석 선택 화면에서 미판매, 선점, 판매 완료 및 판매 제한 상태를 모두 표시하기 위해 상태 조건은 적용하지 않는다.
    List<SessionSeat> findBySessionIdOrderBySessionSeatIdAsc(Long sessionId);
}