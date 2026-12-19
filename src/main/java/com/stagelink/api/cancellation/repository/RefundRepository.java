package com.stagelink.api.cancellation.repository;

import com.stagelink.api.cancellation.entity.Refund;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

// refund 테이블의 결제별 환불 정보를 조회하고 저장한다.
public interface RefundRepository
        extends JpaRepository<Refund, Long> {

    // 동일 요청으로 처리한 환불 내역을 확인한다.
    Optional<Refund> findByIdempotencyKey(
            String idempotencyKey
    );

    // 하나의 취소에 연결된 결제별 환불 내역을 조회한다.
    List<Refund> findByCancellationIdOrderByRefundIdAsc(
            Long cancellationId
    );

    // 회원탈퇴 전에 진행 중인 거래를 확인한다.
    boolean existsByPaymentIdInAndStatusIn(List<Long> ids, List<String> statuses);

    List<Refund> findByPaymentId(Long paymentId);

    List<Refund> findByStatus(String status);
}
