package com.stagelink.api.transfer.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

// transfer_status_history 테이블의 양도 상태 변경 이력을 관리한다.
// 양도 매물과 양도 주문의 상태 변경 원인 및 처리 주체를 기록한다.
// 하나의 이력에는 매물 ID와 주문 ID 중 하나만 저장한다.
@Entity
@Table(name = "transfer_status_history")
@Getter
@Setter
@NoArgsConstructor
public class TransferStatusHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "history_id")
    private Long historyId;

    // 상태가 변경된 양도 매물 ID
    // 주문 상태 변경 이력인 경우 NULL을 저장한다.
    @Column(name = "listing_id")
    private Long listingId;

    // 상태가 변경된 양도 주문 ID
    // 매물 상태 변경 이력인 경우 NULL을 저장한다.
    @Column(name = "transfer_order_id")
    private Long transferOrderId;

    // 변경 이전 상태
    // 최초 등록 또는 생성 이력인 경우 NULL을 저장한다.
    @Column(name = "from_status", length = 30)
    private String fromStatus;

    // 변경 이후 상태
    @Column(name = "to_status", nullable = false, length = 30)
    private String toStatus;

    // 등록, 취소, 만료 등 상태 변경 원인을 구분하는 코드
    @Column(name = "reason_code", nullable = false, length = 40)
    private String reasonCode;

    // 상태 변경을 요청하거나 처리한 회원 ID
    // 서버 자동 만료 등 시스템 처리인 경우 NULL을 저장한다.
    @Column(name = "actor_id")
    private Long actorId;

    // 상태 변경 발생 시각(UTC)
    @Column(name = "occurred_at", nullable = false)
    private LocalDateTime occurredAt;
}