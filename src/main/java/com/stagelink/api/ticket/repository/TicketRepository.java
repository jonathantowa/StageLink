package com.stagelink.api.ticket.repository;

import com.stagelink.api.ticket.entity.Ticket;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.util.List;
import java.util.Optional;

public interface TicketRepository extends JpaRepository<Ticket, Long> {

    // reservation_item_id를 기준으로 기존 티켓을 조회하여 중복 발급을 방지한다.
    Optional<Ticket> findByReservationItemId(Long reservationItemId);

    // 현재 소유 회원의 티켓을 발급일시 및 티켓 ID 내림차순으로 조회한다.
    List<Ticket> findByOwnerMemberIdOrderByIssuedAtDescTicketIdDesc(Long ownerMemberId);

    // ticket_id와 owner_member_id를 함께 조회하여 타인의 티켓 접근을 차단한다.
    Optional<Ticket> findByTicketIdAndOwnerMemberId(Long ticketId, Long ownerMemberId);

    // ticket_id를 기준으로 티켓을 비관적 쓰기 잠금 상태로 조회한다.
    // TransferService의 양도 등록, 직접 취소 및 자동 만료 처리에서 사용한다.
    // 이후 티켓 소유권 이전, 예매 취소 및 현장 입장 검증에서도 재사용한다.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Ticket> findLockedByTicketId(Long ticketId);

    java.util.List<Ticket> findByReservationItemIdInOrderByTicketIdAsc(java.util.List<Long> ids);
}
