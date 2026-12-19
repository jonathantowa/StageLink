package com.stagelink.api.ticket.repository;

import com.stagelink.api.ticket.entity.TicketAccessCode;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

// ticket_access_code 테이블의 입장 인증정보를 조회하고 저장한다.
// 티켓별 최초 인증정보 발급, 동적 QR 조회 및
// 향후 인증정보 폐기와 재발급 처리에 사용한다.
public interface TicketAccessCodeRepository
        extends JpaRepository<TicketAccessCode, Long> {

    java.util.List<TicketAccessCode> findByStatusAndTokenHashStartingWith(String status, String prefix);

    // ticket_access_code 테이블에서 ticket_id가 일치하는
    // 입장 인증정보를 code_version 내림차순으로 정렬하여
    // 가장 최근에 발급된 인증정보 1건을 조회한다.
    //
    // TicketAccessCodeService에서 최초 발급 여부를 확인하고
    // 향후 재발급 시 다음 code_version을 결정할 때 사용한다.
    Optional<TicketAccessCode>
    findFirstByTicketIdOrderByCodeVersionDesc(Long ticketId);

    // ticket_access_code 테이블에서 ticket_id와 status가
    // 모두 일치하는 입장 인증정보를 조회한다.
    //
    // TicketAccessCodeService에서 현재 티켓 소유자의
    // ACTIVE 상태 입장 인증정보를 조회할 때 사용한다.
    Optional<TicketAccessCode>
    findByTicketIdAndStatus(Long ticketId, String status);
}
