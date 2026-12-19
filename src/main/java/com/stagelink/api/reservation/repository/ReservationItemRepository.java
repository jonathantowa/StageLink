package com.stagelink.api.reservation.repository;

import com.stagelink.api.reservation.entity.ReservationItem;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

// reservation_item 테이블의 예매 상세 조회 및 데이터 변경을 담당한다.
// 회원별 예매 수량 집계, 좌석 선점 소유 관계 확인 및 선점 만료 처리에 사용한다.
public interface ReservationItemRepository extends JpaRepository<ReservationItem, Long> {

    // 예매 주문에 포함된 좌석별 상세 목록 조회
    // 사용 기능(예정): ReservationService.holdSeats(), ReservationService.expireReservation()
    // reservation_item 테이블에서 reservation_id가 일치하는 상세를 조회한다.
    // session_seat_id를 숫자 PK 오름차순으로 정렬하여 반환한다.
    // 멱등성 검증 시 기존 주문에 포함된 좌석과 신규 요청 좌석을 비교하는 데 사용한다.
    // 선점 만료 시 해당 주문이 선점한 좌석을 확인하는 데 사용한다.
    // 정렬된 좌석 ID를 기준으로 좌석 잠금 순서를 통일하여 교착상태 발생 가능성을 줄인다.
    // 이 메서드 자체는 비관적 잠금을 적용하지 않는다.
    List<ReservationItem> findByReservationIdOrderBySessionSeatIdAsc(Long reservationId);

    // 회원의 유효한 예매 상세 수량 집계
    // 사용 기능(예정): ReservationService.holdSeats()
    // reservation_item 테이블에서 reservation_id가 전달받은 주문 ID 목록에 포함되고,
    // status가 전달받은 상태 목록에 포함되는 상세의 개수를 반환한다.
    // PENDING 및 VALID 상태의 상세를 집계하여 기존 선점 및 확정 좌석 수량을 확인한다.
    // CANCELLED 및 EXPIRED 상태의 상세는 유효 예매 수량에서 제외한다.
    // performance_session 테이블의 max_tickets_per_member를 초과하는 예매를 방지한다.
    long countByReservationIdInAndStatusIn(List<Long> reservationIds, List<String> statuses);

    // 회차별 판매 좌석의 유효한 예매 상세 단건 조회
    // 사용 기능(예정): ReservationService.holdSeats(), ReservationService.expireReservation()
    // reservation_item 테이블에서 session_seat_id가 일치하고,
    // status가 전달받은 상태 목록에 포함되는 상세를 조회한다.
    // PENDING 및 VALID 상태를 기준으로 현재 유효한 좌석 선점 및 예매 관계를 확인한다.
    // DB의 조건부 UNIQUE 인덱스에 따라 해당 상태의 상세는 좌석당 최대 한 건만 존재한다.
    // 선점 만료 시 조회된 상세의 reservation_id와 만료 대상 주문의 ID를 비교한다.
    // 이전 주문의 만료 처리로 다른 주문이 선점한 좌석이 복구되는 것을 방지한다.
    // 실제 좌석 상태 변경은 session_seat의 비관적 잠금 획득 후 처리한다.
    Optional<ReservationItem> findBySessionSeatIdAndStatusIn(Long sessionSeatId, List<String> statuses);

    java.util.List<ReservationItem> findByReservationIdIn(java.util.List<Long> ids);
}
