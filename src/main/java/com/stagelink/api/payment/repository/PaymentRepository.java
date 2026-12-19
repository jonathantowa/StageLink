package com.stagelink.api.payment.repository;

import com.stagelink.api.payment.entity.Payment;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

// payment 테이블의 결제 정보 조회 및 저장을 담당한다.
// PaymentService의 결제 요청, 승인, 실패, 조회 및 복구 처리에서 사용한다.
// ReservationService의 선점 만료 처리에서도 결제 진행 상태를 확인할 때 사용한다.
// TransferService의 양도 구매 주문 만료 처리에서도 결제 진행 상태를 확인한다.
public interface PaymentRepository extends JpaRepository<Payment, Long> {

    // payment.payer_member_id와 idempotency_key가 일치하는 결제 정보를 조회한다.
    // PaymentService의 결제 요청 처리에서 동일 요청의 중복 생성을 방지한다.
    // DB의 UNIQUE(payer_member_id, idempotency_key) 제약조건과 함께 사용한다.
    Optional<Payment> findByPayerMemberIdAndIdempotencyKey(
            Long payerMemberId,
            String idempotencyKey
    );

    // payment.payment_no와 일치하는 결제 정보를 조회한다.
    // 토스페이먼츠에서 전달한 orderId를 내부 결제 정보와 연결할 때 사용한다.
    Optional<Payment> findByPaymentNo(String paymentNo);

    // payment.payment_id를 기준으로 결제 정보를 비관적 쓰기 잠금 상태로 조회한다.
    // 결제 승인 사전 검증, 승인 결과 반영 및 복구 처리에서 사용한다.
    //
    // 예매 결제는 reservation 잠금을 먼저 획득한다.
    // 양도 결제는 ticket → transfer_listing → transfer_order
    // 순서로 잠금을 획득한 후 호출한다.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Payment> findByPaymentId(Long paymentId);

    // payment.reservation_id와 status가 일치하는 유효 결제 정보를 조회한다.
    // 동일 예매 주문의 PENDING 또는 APPROVED 결제 존재 여부를 확인한다.
    // 신규 결제 요청 및 선점 만료 처리에서 기존 결제의 상태 변경을 보호한다.
    // 반드시 reservation 잠금을 먼저 획득한 후 호출한다.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Payment> findByReservationIdAndStatusIn(
            Long reservationId,
            List<String> statuses
    );

    // payment.transfer_order_id와 status가 일치하는 결제 정보를 조회한다.
    //
    // 동일 양도 주문의 PENDING 또는 APPROVED 결제 존재 여부를 확인한다.
    //
    // 호출 위치:
    // PaymentService의 양도 결제 요청 및 승인 처리
    // TransferService의 양도 구매 주문 만료 처리
    //
    // ticket → transfer_listing → transfer_order 잠금을
    // 먼저 획득한 후 결제 정보를 잠금 조회한다.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Payment> findByTransferOrderIdAndStatusIn(
            Long transferOrderId,
            List<String> statuses
    );

    // payment.provider_transaction_id와 일치하는 결제 정보를 조회한다.
    // 토스페이먼츠 paymentKey가 다른 결제에 사용되었는지 확인한다.
    // DB의 provider_transaction_id UNIQUE 제약조건과 함께 중복 결제를 방지한다.
    Optional<Payment> findByProviderTransactionId(
            String providerTransactionId
    );

    // payment.payment_id와 payer_member_id가 일치하는 결제 정보를 조회한다.
    // PaymentService에서 로그인 회원 본인의 결제 상세 정보를 반환할 때 사용한다.
    Optional<Payment> findByPaymentIdAndPayerMemberId(
            Long paymentId,
            Long payerMemberId
    );

    // payment.reservation_id와 payer_member_id가 일치하는 결제 내역을 조회한다.
    // 동일 예매 주문에 대한 결제 실패 및 재결제 내역을 최신 결제부터 반환한다.
    List<Payment> findByReservationIdAndPayerMemberIdOrderByPaymentIdDesc(
            Long reservationId,
            Long payerMemberId
    );

    // payment.transfer_order_id와 payer_member_id가 일치하는 결제 내역을 조회한다.
    //
    // payment_id 내림차순으로 정렬하여 최신 결제부터 반환한다.
    // PaymentService의 양도 구매 주문별 결제 내역 조회에서 사용한다.
    List<Payment> findByTransferOrderIdAndPayerMemberIdOrderByPaymentIdDesc(
            Long transferOrderId,
            Long payerMemberId
    );

    // payment.status가 PENDING이고 provider_transaction_id가 존재하는 결제를 조회한다.
    // updated_at을 기준으로 일정 시간이 지난 미확정 결제를 복구 대상으로 선정한다.
    // 오래된 결제부터 조회하여 토스페이먼츠 결제 조회 API를 통해 실제 상태를 확인한다.
    // 복구 대상 조회에서는 잠금을 획득하지 않으며 개별 복구 트랜잭션에서 다시 검증한다.
    //
    // 예매 결제와 양도 결제 모두 동일한 복구 대상 조회 메서드를 사용한다.
    List<Payment> findByStatusAndProviderTransactionIdIsNotNullAndUpdatedAtLessThanEqualOrderByUpdatedAtAsc(
            String status,
            LocalDateTime updatedAt
    );

    // 회원탈퇴 전에 진행 중인 거래를 확인한다.
    boolean existsByPayerMemberIdAndStatus(Long memberId, String status);
    java.util.List<Payment> findByPayerMemberId(Long memberId);
}
