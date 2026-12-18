package com.stagelink.api.ticket.controller;

import com.stagelink.api.ticket.dto.TicketDTO;
import com.stagelink.api.ticket.service.TicketService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/tickets")
@RequiredArgsConstructor
public class TicketRestController {

    private final TicketService ticketService;

    // 현재 로그인 회원이 소유한 모바일 티켓 목록을 조회한다.
    // 티켓 소유권 및 상태 변경 이후 이전 응답이 재사용되지 않도록 캐시 저장을 방지한다.
    @GetMapping
    public ResponseEntity<List<TicketDTO>> selectTickets(Principal principal) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(ticketService.selectTickets(principal));
    }

    // ticket_id와 현재 로그인 회원의 owner_member_id를 기준으로 본인 티켓만 조회한다.
    @GetMapping("/{ticketId}")
    public ResponseEntity<TicketDTO> selectTicket(@PathVariable Long ticketId, Principal principal) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(ticketService.selectTicket(ticketId, principal));
    }
}