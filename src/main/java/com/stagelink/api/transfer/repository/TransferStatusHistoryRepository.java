package com.stagelink.api.transfer.repository;

import com.stagelink.api.transfer.entity.TransferStatusHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

// transfer_status_history 테이블의 양도 상태 변경 이력을 관리한다.
// 양도 매물 및 양도 주문의 상태 변경 과정을 저장하고 조회한다.
public interface TransferStatusHistoryRepository
        extends JpaRepository<TransferStatusHistory, Long> {

    // listing_id를 조건으로 양도 매물의 상태 변경 이력을 조회한다.
    // 발생 시각 및 이력 ID 오름차순으로 정렬한다.
    // TransferService의 양도 매물 상태 변경 이력 조회에서 사용한다.
    List<TransferStatusHistory>
    findByListingIdOrderByOccurredAtAscHistoryIdAsc(
            Long listingId
    );

    // transfer_order_id를 조건으로 양도 주문의 상태 변경 이력을 조회한다.
    // 발생 시각 및 이력 ID 오름차순으로 정렬한다.
    // TransferService의 양도 주문 상태 변경 이력 조회에서 사용한다.
    List<TransferStatusHistory>
    findByTransferOrderIdOrderByOccurredAtAscHistoryIdAsc(
            Long transferOrderId
    );
}