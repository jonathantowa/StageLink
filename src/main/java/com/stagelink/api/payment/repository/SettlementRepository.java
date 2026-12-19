package com.stagelink.api.payment.repository;

import com.stagelink.api.payment.entity.Settlement;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

// settlement 테이블의 판매자 정산 정보를 조회하고 저장한다.
//
// TransferService의 유료 양도 거래 완료 및 재처리에서 사용한다.
//
// 양도 주문당 하나의 정산 정보만 생성하며,
// DB의 UNIQUE 제약조건과 함께 중복 정산을 방지한다.
public interface SettlementRepository
        extends JpaRepository<Settlement, Long> {

    // transfer_order_id가 일치하는 판매자 정산 정보를 조회한다.
    //
    // 유료 양도 거래 완료 및 재처리 과정에서
    // 기존 정산 정보의 존재 여부를 확인한다.
    //
    // 판매자 정산 상세 정보를 조회할 때도 사용한다.
    Optional<Settlement> findByTransferOrderId(
            Long transferOrderId
    );
}