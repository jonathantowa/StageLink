package com.stagelink.api.cancellation.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

// cancellation 테이블의 예매 및 양도 주문 취소 정보를 관리한다.
@Entity
@Table(name = "cancellation")
@Getter
@Setter
@NoArgsConstructor
public class Cancellation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "cancellation_id")
    private Long cancellationId;

    @Column(name = "cancellation_no", nullable = false, length = 40)
    private String cancellationNo;

    // 원예매 취소 시 예매 ID를 저장한다.
    @Column(name = "reservation_id")
    private Long reservationId;

    // 양도 주문 취소 시 주문 ID를 저장한다. 예매 ID와 동시에 지정하지 않는다.
    @Column(name = "transfer_order_id")
    private Long transferOrderId;

    // 취소를 요청한 회원 ID
    @Column(name = "requested_by")
    private Long requestedBy;

    // 관객 요청, 공연 취소 등 취소 사유를 구분한다.
    @Column(name = "reason_code", nullable = false, length = 40)
    private String reasonCode;

    @Column(name = "reason_detail", length = 500)
    private String reasonDetail;

    // REQUESTED: 요청, COMPLETED: 완료, REJECTED: 거절, FAILED: 실패
    @Column(name = "status", nullable = false, length = 30)
    private String status;

    // 동일한 요청을 다시 처리하지 않도록 요청 식별자를 보관한다.
    @Column(name = "idempotency_key", nullable = false, length = 100)
    private String idempotencyKey;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
