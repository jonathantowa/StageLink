package com.stagelink.api.transfer.repository;

import com.stagelink.api.transfer.entity.TransferOrder;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

// transfer_order 테이블의 양도 구매 주문 정보를 조회하고 저장한다.
//
// TransferService의 공개 양도 구매 신청, 지정 양도 수락 및 거절,
// 구매 주문 조회, 결제 대기 주문 만료 처리에서 사용한다.
//
// PaymentService의 양도 결제 요청, 승인 및 복구 처리에서도 사용한다.
public interface TransferOrderRepository
        extends JpaRepository<TransferOrder, Long> {

    // transfer_order.transfer_order_id를 기준으로 양도 주문을 조회한다.
    //
    // 비관적 쓰기 잠금을 획득하여 동일 양도 주문의
    // 동시 수락, 결제 승인 및 만료 처리를 방지한다.
    //
    // ticket → transfer_listing → transfer_order
    // 순서로 잠금을 획득한다.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<TransferOrder> findLockedByTransferOrderId(
            Long transferOrderId
    );

    // transfer_order.listing_id와 status가 일치하는 주문을 조회한다.
    //
    // 동일 양도 매물에 진행 중인 구매 주문이 존재하는지 확인한다.
    // 공개 양도 구매 신청, 양도 철회 및 만료 처리에서 사용한다.
    //
    // 티켓 및 양도 매물 잠금을 먼저 획득한 후 호출한다.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<TransferOrder> findLockedByListingIdAndStatusIn(
            Long listingId,
            List<String> statuses
    );

    // transfer_order.listing_id와 status가 일치하는 주문을 조회한다.
    //
    // 지정 양도 주문 조회 및 완료된 양도 거래 확인에 사용한다.
    Optional<TransferOrder> findByListingIdAndStatus(
            Long listingId,
            String status
    );

    // transfer_order.buyer_id가 로그인 회원과 일치하는
    // 양도 구매 주문 목록을 조회한다.
    //
    // created_at 내림차순, transfer_order_id 내림차순으로 정렬한다.
    // TransferService의 내 양도 구매 주문 조회에서 사용한다.
    List<TransferOrder> findByBuyerIdOrderByCreatedAtDescTransferOrderIdDesc(
            Long buyerId
    );

    // transfer_order.buyer_id와 idempotency_key가 일치하는
    // 기존 양도 구매 주문을 조회한다.
    //
    // 동일 구매 요청의 중복 처리를 방지하며,
    // DB의 UNIQUE 제약조건과 함께 멱등성을 보장한다.
    Optional<TransferOrder> findByBuyerIdAndIdempotencyKey(
            Long buyerId,
            String idempotencyKey
    );

    // transfer_order 테이블에서 결제 가능 시간이 만료된 주문을 조회한다.
    //
    // 조회 조건:
    // status = PENDING_PAYMENT
    // expires_at <= 현재 시각
    //
    // expires_at 오름차순, transfer_order_id 오름차순으로 정렬한다.
    //
    // TransferService의 결제 대기 주문 자동 만료 처리에서 사용한다.
    //
    // 후보 조회 단계에서는 잠금을 획득하지 않는다.
    // 개별 주문 처리 트랜잭션에서 비관적 잠금을 획득하고
    // 실제 주문 상태와 결제 상태를 다시 검증한다.
    List<TransferOrder>
    findByStatusAndExpiresAtLessThanEqualOrderByExpiresAtAscTransferOrderIdAsc(
            String status,
            LocalDateTime expiresAt
    );

    List<TransferOrder> findByStatusOrderByTransferOrderIdAsc(String status);

    // 회원탈퇴 전에 진행 중인 거래를 확인한다.
    boolean existsByBuyerIdAndStatusIn(Long memberId, java.util.List<String> statuses);
    java.util.List<TransferOrder> findByListingIdIn(java.util.List<Long> ids);

    long countByStatus(String status);
}
