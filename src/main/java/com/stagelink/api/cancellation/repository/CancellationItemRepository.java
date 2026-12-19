package com.stagelink.api.cancellation.repository;

import com.stagelink.api.cancellation.entity.CancellationItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

// cancellation_item 테이블의 티켓별 취소 상세 정보를 조회하고 저장한다.
public interface CancellationItemRepository
        extends JpaRepository<CancellationItem, Long> {

    // 해당 취소에 포함된 예매 상세를 식별자 순으로 조회한다.
    List<CancellationItem> findByCancellationIdOrderByReservationItemIdAsc(
            Long cancellationId
    );
}
