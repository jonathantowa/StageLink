package com.stagelink.api.ticket.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "ticket")
@Getter
@Setter
@NoArgsConstructor
public class Ticket {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ticket_id")
    private Long ticketId;

    @Column(name = "ticket_no", nullable = false, unique = true, length = 40)
    private String ticketNo;

    // 예매 상세 1건당 티켓 1건만 발급하도록 UNIQUE 제약을 적용한다.
    @Column(name = "reservation_item_id", nullable = false, unique = true)
    private Long reservationItemId;

    // 최초 발급 시 예매 회원을 저장하며, 이후 양도 시 현재 소유자로 변경한다.
    @Column(name = "owner_member_id", nullable = false)
    private Long ownerMemberId;

    // ACTIVE: 유효, LOCKED: 잠금, USED: 사용 완료, VOID: 무효
    @Column(name = "status", nullable = false, length = 30)
    private String status;

    @Column(name = "issued_at", nullable = false)
    private LocalDateTime issuedAt;

    // 실제 입장 처리 전까지 NULL을 유지한다.
    @Column(name = "used_at")
    private LocalDateTime usedAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}