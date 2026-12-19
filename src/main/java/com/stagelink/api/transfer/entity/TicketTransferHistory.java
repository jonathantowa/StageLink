package com.stagelink.api.transfer.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

// ticket_transfer_history 테이블의 티켓 소유권 이전 이력을 관리한다.
//
// 양도 거래가 완료될 때 기존 티켓 ID를 유지하면서
// 이전 소유자와 신규 소유자, 기존 입장 코드와 신규 입장 코드를 기록한다.
//
// 양도 주문당 하나의 이전 이력만 생성할 수 있다.
@Entity
@Table(name = "ticket_transfer_history")
@Getter
@Setter
@NoArgsConstructor
public class TicketTransferHistory {

    // 티켓 소유권 이전 이력의 기본키
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "event_id")
    private Long eventId;

    // 소유권 이전의 근거가 되는 양도 구매 주문
    // 동일 주문의 중복 소유권 이전을 방지한다.
    @Column(name = "transfer_order_id", nullable = false, unique = true)
    private Long transferOrderId;

    // 소유권이 이전되는 기존 모바일 티켓
    // 양도 과정에서 새로운 티켓 ID를 생성하지 않는다.
    @Column(name = "ticket_id", nullable = false)
    private Long ticketId;

    // 양도 이전 티켓 소유자
    @Column(name = "from_member_id", nullable = false)
    private Long fromMemberId;

    // 양도 완료 이후 신규 티켓 소유자
    @Column(name = "to_member_id", nullable = false)
    private Long toMemberId;

    // 양도 과정에서 REVOKED 처리한 기존 입장 코드
    @Column(name = "old_access_code_id", nullable = false, unique = true)
    private Long oldAccessCodeId;

    // 신규 소유자에게 발급한 입장 코드
    @Column(name = "new_access_code_id", nullable = false, unique = true)
    private Long newAccessCodeId;

    // 티켓 소유권 이전 완료 시각
    // DB에는 UTC 기준으로 저장한다.
    @Column(name = "occurred_at", nullable = false)
    private LocalDateTime occurredAt;
}