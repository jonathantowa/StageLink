package com.stagelink.api.payment.repository;

import com.stagelink.api.payment.entity.PaymentHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

// payment_history 테이블의 결제 처리 이력 조회 및 저장을 담당한다.
// PaymentService에서 결제 요청, 승인, 실패 및 취소에 대한 이력을 저장할 때 사용한다.
// 기존 결제 이력을 수정하거나 삭제하지 않고 새로운 이벤트를 추가한다.
public interface PaymentHistoryRepository extends JpaRepository<PaymentHistory, Long> {

    // payment_history.payment_id와 일치하는 결제 처리 이력을 조회한다.
    // PaymentService에서 해당 결제의 전체 상태 변경 과정을 반환할 때 사용한다.
    // occurred_at 오름차순으로 정렬하고 동일 시각의 이벤트는 event_id 오름차순으로 정렬한다.
    List<PaymentHistory> findByPaymentIdOrderByOccurredAtAscEventIdAsc(Long paymentId);
}