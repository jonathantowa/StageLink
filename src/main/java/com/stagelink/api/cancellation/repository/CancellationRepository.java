package com.stagelink.api.cancellation.repository;

import com.stagelink.api.cancellation.entity.Cancellation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

// cancellation 테이블의 예매 및 양도 주문 취소 정보를 조회하고 저장한다.
public interface CancellationRepository
        extends JpaRepository<Cancellation, Long> {

    // 동일한 취소 요청의 기존 처리 결과를 조회한다.
    Optional<Cancellation> findByIdempotencyKey(
            String idempotencyKey
    );

    // 한 예매에서 여러 차례 발생한 부분 취소를 최신순으로 조회한다.
    List<Cancellation> findByReservationIdOrderByCancellationIdDesc(
            Long reservationId
    );

    // 양도 주문에 연결된 취소 내역을 조회한다.
    List<Cancellation> findByTransferOrderIdOrderByCancellationIdDesc(
            Long transferOrderId
    );

    // 원예매 취소와 양수인이 돌려받은 양도 결제를 한 목록으로 조회한다.
    List<Cancellation> findByReservationIdInOrTransferOrderIdInOrderByCancellationIdDesc(
            List<Long> reservationIds, List<Long> orderIds);

    // 회원탈퇴 전에 진행 중인 거래를 확인한다.
    boolean existsByRequestedByAndStatus(Long memberId, String status);
}
