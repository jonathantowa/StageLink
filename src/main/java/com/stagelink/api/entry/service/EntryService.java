package com.stagelink.api.entry.service;

import com.stagelink.api.entry.dto.EntryDTO;
import com.stagelink.api.backoffice.service.BackofficeService;
import com.stagelink.api.performance.repository.*;
import com.stagelink.api.reservation.repository.*;
import com.stagelink.api.ticket.repository.TicketRepository;
import com.stagelink.api.ticket.service.TicketAccessCodeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.time.*;

@Service
@RequiredArgsConstructor
public class EntryService {

    private final BackofficeService backoffice;
    private final PerformanceSessionRepository sessions;
    private final PerformanceRepository performances;
    private final ReservationItemRepository items;
    private final ReservationRepository reservations;
    private final TicketRepository tickets;
    private final TicketAccessCodeService codes;

    // 스캔한 티켓을 잠근 후 담당 회차, 사용 상태와 현재 발급 코드를 검증한다.
    @Transactional
    public EntryDTO admit(String login, EntryDTO.Request request) {
        Long organizerId = backoffice.organizerId(login);
        Long sessionId = Long.valueOf(request.getSessionId());
        var session = sessions.findById(sessionId).orElseThrow(this::invalid);
        performances.findByPerformanceIdAndStatus(session.getPerformanceId(), "PUBLISHED")
                .filter(p -> organizerId.equals(p.getOrganizerId())).orElseThrow(this::invalid);
        String token = request.getToken();
        if (!token.matches("STAGELINK-QR-V1:[1-9][0-9]{0,17}:[0-9]{1,10}:[0-9]{1,18}:[A-Za-z0-9_-]{43}"))
            throw invalid();
        var ticket = tickets.findLockedByTicketId(Long.valueOf(token.split(":")[1])).orElseThrow(this::invalid);
        var item = items.findById(ticket.getReservationItemId()).filter(i -> "VALID".equals(i.getStatus()))
                .orElseThrow(this::invalid);
        reservations.findById(item.getReservationId()).filter(r -> sessionId.equals(r.getSessionId())
                && ("CONFIRMED".equals(r.getStatus()) || "PARTIALLY_CANCELLED".equals(r.getStatus())))
                .orElseThrow(this::invalid);
        LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);
        if (!("OPEN".equals(session.getStatus()) || "CLOSED".equals(session.getStatus()))
                || now.isBefore(session.getStartsAt().minusHours(1)) || !now.isBefore(session.getEndsAt()))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "입장 가능한 회차 또는 시간이 아닙니다.");
        if ("USED".equals(ticket.getStatus()))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "이미 입장한 티켓입니다.");
        var code = codes.validateAccessCode(ticket, token);
        ticket.setStatus("USED");
        ticket.setUsedAt(now);
        ticket.setUpdatedAt(now);
        code.setStatus("USED");
        code.setUsedAt(now);
        return new EntryDTO(ticket.getTicketId().toString(), "ACCEPTED", now.toInstant(ZoneOffset.UTC));
    }

    private ResponseStatusException invalid() {
        return new ResponseStatusException(HttpStatus.CONFLICT, "회차와 입장 QR을 확인해 주세요.");
    }
}
