package com.stagelink.api.ticket.repository;

import com.stagelink.api.ticket.entity.Ticket;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TicketRepository extends JpaRepository<Ticket, Long> {

    // reservation_item_id를 기준으로 기존 티켓을 조회하여 중복 발급을 방지한다.
    Optional<Ticket> findByReservationItemId(Long reservationItemId);

    // 현재 소유 회원의 티켓을 발급일시 및 티켓 ID 내림차순으로 조회한다.
    List<Ticket> findByOwnerMemberIdOrderByIssuedAtDescTicketIdDesc(Long ownerMemberId);

    // ticket_id와 owner_member_id를 함께 조회하여 타인의 티켓 접근을 차단한다.
    Optional<Ticket> findByTicketIdAndOwnerMemberId(Long ticketId, Long ownerMemberId);
}