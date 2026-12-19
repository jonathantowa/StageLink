package com.stagelink.api.transfer.repository;

import com.stagelink.api.transfer.entity.TicketTransferHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

// ticket_transfer_history 테이블의 티켓 소유권 이전 이력을
// 조회하고 저장한다.
//
// TransferService의 양도 거래 완료 및 재처리에서 사용한다.
// DB의 UNIQUE 제약조건과 함께 동일 양도 주문에 대한
// 중복 소유권 이전 이력 생성을 방지한다.
public interface TicketTransferHistoryRepository
        extends JpaRepository<TicketTransferHistory, Long> {

    // transfer_order_id가 일치하는 소유권 이전 이력을 조회한다.
    //
    // 양도 완료 요청 및 재처리 과정에서
    // 이미 처리된 거래인지 확인할 때 사용한다.
    Optional<TicketTransferHistory> findByTransferOrderId(
            Long transferOrderId
    );

    // ticket_id가 일치하는 소유권 이전 이력을 조회한다.
    //
    // occurred_at 내림차순, event_id 내림차순으로 정렬한다.
    // 가장 최근에 완료된 소유권 이전 이력부터 반환한다.
    //
    // 티켓의 양도 이력 조회 및 재양도 검증에서 사용한다.
    List<TicketTransferHistory>
    findByTicketIdOrderByOccurredAtDescEventIdDesc(
            Long ticketId
    );
}