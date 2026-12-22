package com.stagelink.api.reservation.repository;

import com.stagelink.api.reservation.entity.SessionSeat;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.util.List;
import java.util.Optional;

// session_seat 테이블의 회차별 판매 좌석 조회 및 좌석 단위 잠금을 담당한다.
public interface SessionSeatRepository extends JpaRepository<SessionSeat, Long> {

    // 회차별 전체 판매 좌석 및 상태 조회
    // 사용 기능: ReservationService.selectSessionSeatList()
    // session_seat 테이블에서 session_id가 일치하는 좌석을 session_seat_id 오름차순으로 조회한다.
    // 좌석 선택 화면에서 미판매, 선점, 판매 완료 및 판매 제한 상태를 모두 표시하기 위해 상태 조건은 적용하지 않는다.
    List<SessionSeat> findBySessionIdOrderBySessionSeatIdAsc(Long sessionId);

    // 비관적 쓰기 잠금을 적용한 회차별 판매 좌석 단건 조회
    // 사용 기능: ReservationService.holdSeats(), ReservationService.expireReservation() (구현 예정)
    // session_seat 테이블에서 session_seat_id가 일치하는 좌석을 조회한다.
    // PK를 조회 조건으로 사용하므로 최대 한 건을 반환한다.
    // 좌석 선점, 결제 확정 및 선점 만료 처리 간 동시 상태 변경을 방지한다.
    // 잠금 획득 후 session_id와 status를 재검증하여 실제 좌석 상태를 확인한다.
    // 복수 좌석 처리 시 Service에서 session_seat_id를 숫자 오름차순으로 정렬한 후 호출한다.
    // 모든 거래 기능에서 동일한 좌석 잠금 순서를 유지하여 교착상태 발생 가능성을 줄인다.
    // Service의 트랜잭션 내부에서 호출하며 트랜잭션 종료 시 잠금이 해제된다.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<SessionSeat> findBySessionSeatId(Long sessionSeatId);

    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    java.util.Optional<SessionSeat> findLockedBySessionSeatId(Long id);

    @org.springframework.data.jpa.repository.Modifying(flushAutomatically = true)
    @org.springframework.data.jpa.repository.Query("delete from SessionSeat r where r.sessionId = ?1")
    void deleteBySessionId(Long sessionId);
}
