package com.stagelink.api.operations.service;

import com.stagelink.api.member.repository.*;
import com.stagelink.api.member.dto.OrganizerDTO;
import com.stagelink.api.member.dto.MemberRestrictionDTO;
import com.stagelink.api.member.entity.Member;
import com.stagelink.api.performance.entity.Performance;
import com.stagelink.api.performance.repository.*;
import com.stagelink.api.reservation.repository.*;
import com.stagelink.api.ticket.repository.TicketRepository;
import com.stagelink.api.payment.repository.SettlementRepository;
import com.stagelink.api.transfer.repository.TransferOrderRepository;
import com.stagelink.api.cancellation.repository.RefundRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.*;
import java.util.*;
import java.util.stream.Collectors;

// 회원 역할과 주최자 연결을 서버에서 확인하고 허용된 공연만 집계한다.
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class OperationsService {

    private final MemberRepository members;
    private final OrganizerRepository organizers;
    private final MemberRestrictionRepository restrictions;
    private final PerformanceRepository performances;
    private final PerformanceSessionRepository sessions;
    private final CategoryRepository categories;
    private final VenueRepository venues;
    private final ReservationRepository bookings;
    private final ReservationItemRepository items;
    private final TicketRepository tickets;
    private final SettlementRepository settlements;
    private final TransferOrderRepository orders;
    private final RefundRepository refunds;

    private ResponseStatusException denied() {
        return new ResponseStatusException(HttpStatus.FORBIDDEN, "담당 공연 또는 운영 권한을 확인해 주세요.");
    }

    private Member operator(String login, String role) {
        return members.findByLoginIdAndStatus(login, "ACTIVE")
                .filter(m -> role.equals(m.getRole())).orElseThrow(this::denied);
    }

    public Long organizerId(String login) {
        Long id = operator(login, "ORGANIZER").getMemberId();
        return organizers.findByMemberId(id).filter(o -> "ACTIVE".equals(o.getStatus()))
                .orElseThrow(this::denied).getOrganizerId();
    }

    public OrganizerDTO selectOrganizer(String login) {
        var o = organizers.findById(organizerId(login)).orElseThrow(this::denied);
        return new OrganizerDTO(o.getOrganizerId().toString(), o.getMemberId().toString(),
                o.getBusinessNumber(), o.getOrganizerName(), o.getContactPhone(), o.getContactEmail(), o.getStatus(),
                o.getCreatedAt().toInstant(ZoneOffset.UTC), o.getUpdatedAt().toInstant(ZoneOffset.UTC));
    }

    private Instant instant(LocalDateTime time) {
        return time == null ? null : time.toInstant(ZoneOffset.UTC);
    }

    public List<MemberRestrictionDTO> restrictionHistory(Long id) {
        return restrictions.findByMemberIdOrderByStartsAtDesc(id).stream().map(r ->
                new MemberRestrictionDTO(r.getRestrictionId().toString(), id.toString(), r.getRestrictedBy().toString(),
                        r.getRestrictionType(), r.getReason(), instant(r.getStartsAt()), instant(r.getEndsAt()),
                        r.getReleasedBy() == null ? null : r.getReleasedBy().toString(), instant(r.getReleasedAt()),
                        r.getReleaseReason(), instant(r.getCreatedAt()), instant(r.getUpdatedAt()))).toList();
    }

    public record Show(String id, String title, String poster, String status, String reason,
                       String categoryId, String venueId, String description) {}
    public record Session(String id, String showId, Instant start, Instant end, String status,
                          long sold, long used, long cancelled, long sales) {}
    public record Option(String id, String name) {}
    public record Summary(List<Show> shows, List<Session> sessions, List<Option> categories, List<Option> venues,
                          long members, long transfers, long pendingSettlements, long refunded) {}

    public Summary dashboard(String login, boolean admin) {
        if (admin) operator(login, "ADMIN");
        var visible = admin ? performances.findAll() : performances.findByOrganizerId(organizerId(login));
        var shows = visible.stream().map(p -> new Show(p.getPerformanceId().toString(), p.getTitle(), p.getPosterUrl(),
                p.getStatus(), p.getRejectionReason(), p.getCategoryId().toString(), p.getVenueId().toString(), p.getDescription())).toList();
        var times = sessions.findByPerformanceIdInOrderByStartsAtAsc(visible.stream().map(Performance::getPerformanceId).toList());
        var reservations = bookings.findBySessionIdIn(times.stream().map(s -> s.getSessionId()).toList());
        var byBooking = reservations.stream().collect(Collectors.toMap(r -> r.getReservationId(), r -> r.getSessionId()));
        var details = items.findByReservationIdIn(new ArrayList<>(byBooking.keySet()));
        var admitted = tickets.findByReservationItemIdInOrderByTicketIdAsc(details.stream().map(i -> i.getReservationItemId()).toList())
                .stream().filter(t -> "USED".equals(t.getStatus())).map(t -> t.getReservationItemId()).collect(Collectors.toSet());
        var grouped = details.stream().collect(Collectors.groupingBy(i -> byBooking.get(i.getReservationId())));
        var rows = times.stream().map(s -> {
            var all = grouped.getOrDefault(s.getSessionId(), List.of());
            var valid = all.stream().filter(i -> "VALID".equals(i.getStatus())).toList();
            return new Session(s.getSessionId().toString(), s.getPerformanceId().toString(), instant(s.getStartsAt()),
                    instant(s.getEndsAt()), s.getStatus(), valid.size(),
                    valid.stream().filter(i -> admitted.contains(i.getReservationItemId())).count(),
                    all.stream().filter(i -> "CANCELLED".equals(i.getStatus())).count(),
                    valid.stream().mapToLong(i -> i.getFaceAmount() - i.getDiscountAmount()).sum());
        }).toList();
        return new Summary(shows, rows,
                categories.findAll().stream().map(c -> new Option(c.getCategoryId().toString(), c.getCategoryName())).toList(),
                venues.findAll().stream().map(v -> new Option(v.getVenueId().toString(), v.getVenueName())).toList(),
                admin ? members.count() : 0, admin ? orders.countByStatus("COMPLETED") : 0,
                admin ? settlements.countByStatusIn(List.of("PENDING","HELD","PROCESSING","FAILED")) : 0,
                admin ? refunds.findByStatus("COMPLETED").stream().mapToLong(r -> r.getAmount()).sum() : 0);
    }

    public record Submission(String title, String categoryId, String venueId, String poster, String description) {}

    // 승인된 공연은 재신청으로 덮어쓰지 않는다.
    @Transactional
    public String submit(String login, Long key, Submission request) {
        Long owner = organizerId(login);
        var row = key == null ? new Performance() : performances.findLockedByPerformanceId(key)
                .filter(p -> owner.equals(p.getOrganizerId()) && List.of("DRAFT", "REJECTED").contains(p.getStatus()))
                .orElseThrow(this::denied);
        if (request.title() == null || request.title().isBlank() || request.title().length() > 200
                || request.poster() == null || !request.poster().matches("https://.{1,992}")
                || request.categoryId() == null || !request.categoryId().matches("[1-9][0-9]{0,17}")
                || request.venueId() == null || !request.venueId().matches("[1-9][0-9]{0,17}"))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "공연명과 포스터, 장르, 공연장을 확인해 주세요.");
        var now = LocalDateTime.now(ZoneOffset.UTC);
        if (key == null) {
            row.setCreatedAt(now);
            row.setSlug(UUID.randomUUID().toString());
            row.setIntermissionMinutes(0);
            row.setOrganizerId(owner);
        }
        row.setTitle(request.title());
        row.setCategoryId(Long.valueOf(request.categoryId()));
        row.setVenueId(Long.valueOf(request.venueId()));
        if (!venues.existsById(row.getVenueId()) || !categories.existsById(row.getCategoryId())) throw denied();
        row.setDescription(request.description());
        row.setPosterUrl(request.poster());
        row.setStatus("PENDING");
        row.setRejectionReason(null);
        row.setUpdatedAt(now);
        return performances.save(row).getPerformanceId().toString();
    }

    @Transactional
    public void review(String login, Long key, String result, String reason) {
        operator(login, "ADMIN");
        var row = performances.findLockedByPerformanceId(key).filter(p -> "PENDING".equals(p.getStatus()))
                .orElseThrow(this::denied);
        if ("REJECTED".equals(result) && reason != null && !reason.isBlank() && reason.length() <= 500)
            row.setRejectionReason(reason);
        else if (!"PUBLISHED".equals(result))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "반려 사유를 확인해 주세요.");
        row.setStatus(result);
        row.setUpdatedAt(LocalDateTime.now(ZoneOffset.UTC));
    }
}
