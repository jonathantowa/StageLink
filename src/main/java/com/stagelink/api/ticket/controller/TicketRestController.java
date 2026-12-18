package com.stagelink.api.ticket.controller;

import com.stagelink.api.ticket.dto.TicketAccessCodeDTO;
import com.stagelink.api.ticket.dto.TicketDTO;
import com.stagelink.api.ticket.service.TicketAccessCodeService;
import com.stagelink.api.ticket.service.TicketService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

// 모바일 티켓 목록, 상세 정보 및 동적 QR 인증정보를 제공한다.
// Spring Security의 로그인 정보를 Service에 전달하며
// 실제 회원 확인 및 티켓 소유권 검증은 Service에서 처리한다.
@RestController
@RequestMapping("/api/tickets")
@RequiredArgsConstructor
public class TicketRestController {

    private final TicketService ticketService;
    private final TicketAccessCodeService ticketAccessCodeService;

    // 현재 로그인한 회원이 보유한 모바일 티켓 목록을 조회한다.
    // 최초 예매 회원이 아닌 ticket.owner_member_id를 기준으로 조회한다.
    @GetMapping
    public ResponseEntity<List<TicketDTO>> selectTickets(
            Principal principal
    ) {

        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(ticketService.selectTickets(principal));
    }

    // 현재 로그인한 회원이 보유한 모바일 티켓의 상세 정보를 조회한다.
    // 티켓 ID와 현재 소유 회원 ID를 함께 검증한다.
    @GetMapping("/{ticketId}")
    public ResponseEntity<TicketDTO> selectTicket(
            @PathVariable Long ticketId,
            Principal principal
    ) {

        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(ticketService.selectTicket(ticketId, principal));
    }

    // 현재 티켓 소유자의 동적 QR 인증정보를 조회한다.
    //
    // ticket 테이블의 현재 소유권과 ACTIVE 상태를 검증하고
    // ticket_access_code 테이블의 ACTIVE 인증정보를 조회한다.
    //
    // 서버 UTC 시각을 기준으로 60초 시간 구간별
    // HMAC-SHA256 기반의 동적 QR 토큰을 생성하여 반환한다.
    //
    // QR 조회는 DB 상태를 변경하지 않으며
    // 인증정보의 발급 버전도 증가시키지 않는다.
    //
    // 인증 토큰이 브라우저 또는 중간 캐시에 저장되지 않도록
    // Cache-Control: no-store 응답 헤더를 적용한다.
    @GetMapping("/{ticketId}/access-code")
    public ResponseEntity<TicketAccessCodeDTO> selectAccessCode(
            @PathVariable Long ticketId,
            Principal principal
    ) {

        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(
                        ticketAccessCodeService.selectAccessCode(
                                ticketId,
                                principal
                        )
                );
    }
}