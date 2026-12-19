package com.stagelink.api.cancellation.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

// refund 테이블의 결제별 환불 정보를 관리한다.
@Entity
@Table(name = "refund")
@Getter
@Setter
@NoArgsConstructor
public class Refund {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "refund_id")
    private Long refundId;

    @Column(name = "refund_no", nullable = false, length = 40)
    private String refundNo;

    @Column(name = "cancellation_id", nullable = false)
    private Long cancellationId;

    // 환불 대상 결제 ID
    @Column(name = "payment_id", nullable = false)
    private Long paymentId;

    // 실제 환불 대상 금액이 양수인 경우에만 환불 내역을 생성한다.
    @Column(name = "amount", nullable = false, precision = 12, scale = 0)
    private Long amount;

    // REQUESTED: 요청, PROCESSING: 처리 중, COMPLETED: 완료, FAILED: 실패
    @Column(name = "status", nullable = false, length = 30)
    private String status;

    // 동일한 요청을 다시 처리하지 않도록 요청 식별자를 보관한다.
    @Column(name = "idempotency_key", nullable = false, length = 100)
    private String idempotencyKey;

    // 외부 결제사의 환불 식별자
    @Column(name = "provider_refund_id", length = 150)
    private String providerRefundId;

    @Column(name = "failure_code", length = 50)
    private String failureCode;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
