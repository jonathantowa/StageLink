package com.stagelink.api.reservation.repository;

import com.stagelink.api.reservation.entity.Reservation;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

// reservation 테이블의 예매 주문 조회 및 데이터 변경을 담당한다.
// 좌석 선점, 회원별 예매 한도 검증, 멱등성 확인 및 선점 만료 처리에 사용한다.
public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    // 동일 회원의 멱등성 키를 이용한 기존 예매 주문 조회
    // 사용 기능: ReservationService.holdSeats()
    // reservation 테이블에서 member_id와 idempotency_key가 일치하는 주문을 조회한다.
    // DB의 member_id와 idempotency_key 복합 UNIQUE 제약에 따라 최대 한 건을 반환한다.
    // 동일 요청의 재전송으로 신규 주문 및 좌석 선점이 중복 생성되는 것을 방지한다.
    // 최초 조회 시 비관적 잠금을 획득하여 결제 및 선점 만료 처리와의 충돌을 방지한다.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Reservation> findByMemberIdAndIdempotencyKey(Long memberId, String idempotencyKey);

    // 회원의 회차별 예매 주문 목록 조회
    // 사용 기능(예정): ReservationService.holdSeats()
    // reservation 테이블에서 member_id와 session_id가 일치하고,
    // status가 전달받은 상태 목록에 포함되는 예매 주문을 조회한다.
    // 조회된 주문의 reservation_id를 이용하여 유효한 예매 상세 수량을 집계한다.
    // 신규 선점 수량을 포함한 전체 예매 수량이 회차별 예매 한도를 초과하는지 검증한다.
    // 별도의 정렬 조건은 적용하지 않는다.
    List<Reservation> findByMemberIdAndSessionIdAndStatusIn(Long memberId, Long sessionId, List<String> statuses);

    // 선점 유지 시간이 만료된 예매 주문 목록 조회
    // 사용 기능(예정): ReservationService의 선점 만료 대상 조회
    // reservation 테이블에서 status가 PENDING이고,
    // hold_expires_at <= 현재 UTC 시각인 주문을 조회하는 데 사용한다.
    // 조회 결과는 만료 처리 대상이며, 조회 시점 이후 주문 상태가 변경될 수 있다.
    // 실제 만료 처리 전 비관적 잠금을 획득하여 주문 상태와 만료 시각을 다시 검증한다.
    // 별도의 정렬 조건은 적용하지 않는다.
    List<Reservation> findByStatusAndHoldExpiresAtLessThanEqual(String status, LocalDateTime now);

    // 비관적 쓰기 잠금을 적용한 예매 주문 단건 조회
    // 사용 기능(예정): ReservationService.expireReservation() 및 후속 결제 처리
    // reservation 테이블에서 reservation_id가 일치하는 주문을 조회한다.
    // PESSIMISTIC_WRITE를 적용하여 동일 주문의 동시 상태 변경을 방지한다.
    // 결제 확정과 선점 만료가 동시에 처리되어 주문 상태가 불일치하는 것을 방지한다.
    // Service의 트랜잭션 내부에서 호출하며 잠금 획득 후 주문 상태를 재검증한다.
    // 획득한 잠금은 트랜잭션이 종료될 때 해제된다.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Reservation> findByReservationId(Long reservationId);

    // 로그인 회원의 전체 예매 주문 목록 조회
    // 사용 기능: ReservationService.selectReservationList()
    // reservation 테이블에서 member_id가 일치하는 주문을 조회한다.
    // 취소 및 만료된 예매 이력도 확인할 수 있도록 상태 조건은 적용하지 않는다.
    // created_at 내림차순, reservation_id 내림차순으로 최신 주문부터 반환한다.
    List<Reservation> findByMemberIdOrderByCreatedAtDescReservationIdDesc(Long memberId);

    // 로그인 회원의 특정 예매 주문 상세 조회
    // 사용 기능: ReservationService.selectReservation(), selectCheckout()
    // reservation 테이블에서 reservation_id와 member_id가 모두 일치하는 주문을 조회한다.
    // 다른 회원의 예매 주문에 대한 접근을 방지한다.
    // 단순 조회이므로 비관적 잠금을 적용하지 않는다.
    Optional<Reservation> findByReservationIdAndMemberId(Long reservationId, Long memberId);


    // 회원탈퇴 전에 진행 중인 거래를 확인한다.
    boolean existsByMemberIdAndStatus(Long memberId, String status);

    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    java.util.Optional<Reservation> findLockedByReservationId(Long id);

    java.util.List<Reservation> findBySessionIdIn(java.util.List<Long> ids);
}
