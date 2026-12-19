package com.stagelink.api.cancellation.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

// cancellation_item 테이블의 티켓별 취소 상세 정보를 관리한다.
@Entity
@Table(name = "cancellation_item")
@Getter
@Setter
@NoArgsConstructor
public class CancellationItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "cancellation_item_id")
    private Long cancellationItemId;

    @Column(name = "cancellation_id", nullable = false)
    private Long cancellationId;

    // 티켓별 부분 취소의 기준이 되는 예매 상세 ID
    @Column(name = "reservation_item_id", nullable = false)
    private Long reservationItemId;

    // 취소 수수료를 차감하기 전 환불 기준 금액
    @Column(name = "refundable_base_amount", nullable = false, precision = 12, scale = 0)
    private Long refundableBaseAmount;

    // 해당 예매 상세에 적용한 취소 수수료
    @Column(name = "cancel_fee_amount", nullable = false, precision = 12, scale = 0)
    private Long cancelFeeAmount;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
}
