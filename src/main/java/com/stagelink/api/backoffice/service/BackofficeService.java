package com.stagelink.api.backoffice.service;

import com.stagelink.api.member.repository.*;
import com.stagelink.api.performance.service.DiscountService;
import com.stagelink.api.member.dto.OrganizerDTO;
import com.stagelink.api.member.dto.MemberRestrictionDTO;
import com.stagelink.api.member.entity.Member;
import com.stagelink.api.member.entity.MemberRestriction;
import com.stagelink.api.performance.entity.*;
import com.stagelink.api.reservation.entity.SessionSeat;
import com.stagelink.api.cancellation.entity.CancellationPolicy;
import com.stagelink.api.cancellation.entity.CancellationFeeRule;
import com.stagelink.api.cancellation.repository.CancellationPolicyRepository;
import com.stagelink.api.cancellation.repository.CancellationFeeRuleRepository;
import com.stagelink.api.transfer.entity.TransferPolicy;
import com.stagelink.api.transfer.repository.TransferPolicyRepository;
import java.math.BigDecimal;
import com.stagelink.api.performance.repository.*;
import com.stagelink.api.reservation.repository.*;
import com.stagelink.api.ticket.repository.TicketRepository;
import com.stagelink.api.payment.repository.SettlementRepository;
import com.stagelink.api.transfer.repository.TransferOrderRepository;
import com.stagelink.api.cancellation.repository.RefundRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.*;
import java.util.*;
import java.util.stream.Collectors;

// 회원 역할과 주최자 연결을 서버에서 확인하고 허용된 공연만 집계한다.
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BackofficeService {

    private final ImageStorage images;
    private final DiscountService discounts;

    // 공식 좌석배치도를 반영한 공연장만 신규 판매 대행 의뢰를 받는다.
    private static final Set<Long> MAPPED_VENUES = Set.of(110L, 130L, 140L, 113L, 133L,
            114L, 134L, 135L, 136L, 111L, 131L, 141L, 151L);

    private boolean available(Venue venue) {
        return MAPPED_VENUES.contains(venue.getVenueId()) && "ACTIVE".equals(venue.getStatus())
                && seats.existsByVenueIdAndStatus(venue.getVenueId(), "ACTIVE");
    }

    private final MemberRepository members;
    private final OrganizerRepository organizers;
    private final MemberRestrictionRepository restrictions;
    private final PerformanceRepository performances;
    private final PerformanceSessionRepository sessions;
    private final CategoryRepository categories;
    private final VenueRepository venues;
    private final SeatRepository seats;
    private final SeatGradeRepository grades;
    private final SessionPriceRepository prices;
    private final SessionSeatRepository sessionSeats;
    private final CancellationPolicyRepository policies;
    private final CancellationFeeRuleRepository rules;
    private final TransferPolicyRepository transfers;
    private final ReservationRepository bookings;
    private final ReservationItemRepository items;
    private final TicketRepository tickets;
    private final SettlementRepository settlements;
    private final TransferOrderRepository orders;
    private final RefundRepository refunds;

    private ResponseStatusException denied() {
        return new ResponseStatusException(HttpStatus.FORBIDDEN, "담당 공연 또는 운영 권한을 확인해 주세요.");
    }

    Member operator(String login, String role) {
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

    public record RestrictionChange(String account, Long restrictionId, String type, Integer days, String reason) {}

    @Transactional
    public void changeRestriction(String login, RestrictionChange request) {
        Long admin = operator(login, "ADMIN").getMemberId();
        Member target = members.findMemberByLoginId(request.account())
                .filter(m -> "ACTIVE".equals(m.getStatus()) && !"ADMIN".equals(m.getRole()))
                .orElseThrow(this::denied);
        String reason = Objects.toString(request.reason(), "").strip();
        String type = Objects.toString(request.type(), "");
        boolean release = "RELEASE".equals(type);
        if (reason.isBlank() || reason.length() > 500 || (release && request.restrictionId() == null)
                || (!release && (!Set.of("BOOKING", "TRANSFER", "ALL").contains(type)
                || request.days() == null || request.days() < 1 || request.days() > 365)))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "제한 유형, 기간과 사유를 확인해 주세요.");

        LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);
        var rows = restrictions.findByMemberIdOrderByStartsAtDesc(target.getMemberId());
        if (request.restrictionId() != null) {
            var old = rows.stream().filter(r -> request.restrictionId().equals(r.getRestrictionId())
                    && r.getReleasedAt() == null && !r.getStartsAt().isAfter(now)
                    && (r.getEndsAt() == null || r.getEndsAt().isAfter(now))).findFirst()
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.CONFLICT, "현재 적용 중인 제한이 아닙니다."));
            old.setReleasedAt(now);
            old.setReleasedBy(admin);
            old.setReleaseReason(reason);
            old.setUpdatedAt(now);
            if (release) return;
        }
        LocalDateTime end = now.plusDays(request.days());
        if (rows.stream().anyMatch(r -> r.getReleasedAt() == null && r.getStartsAt().isBefore(end)
                && (r.getEndsAt() == null || r.getEndsAt().isAfter(now))
                && ("ALL".equals(type) || "ALL".equals(r.getRestrictionType()) || type.equals(r.getRestrictionType()))))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "같은 기간에 적용되는 제한이 있습니다.");
        MemberRestriction row = new MemberRestriction();
        row.setMemberId(target.getMemberId());
        row.setRestrictedBy(admin);
        row.setRestrictionType(type);
        row.setReason(reason);
        row.setStartsAt(now);
        row.setEndsAt(end);
        row.setCreatedAt(now);
        row.setUpdatedAt(now);
        restrictions.save(row);
    }

    public record AccountRow(String loginId, String role, String status, Instant joined, long restrictions) {}

    @Transactional(readOnly = true)
    public List<AccountRow> accounts(String login) {
        operator(login, "ADMIN");
        var counts = restrictions.findAll().stream().collect(java.util.stream.Collectors.groupingBy(
                r -> r.getMemberId(), java.util.stream.Collectors.counting()));
        return members.findAll().stream().map(m -> new AccountRow(m.getLoginId(), m.getRole(), m.getStatus(),
                instant(m.getCreatedAt()), counts.getOrDefault(m.getMemberId(), 0L))).toList();
    }

    @Transactional(readOnly = true)
    public List<MemberRestrictionDTO> accountHistory(String login, String account) {
        operator(login, "ADMIN");
        return restrictionHistory(login, members.findByLoginId(account).orElseThrow(this::denied).getMemberId());
    }

    public record Contact(@jakarta.validation.constraints.NotBlank @jakarta.validation.constraints.Email
                          @jakarta.validation.constraints.Size(max=254) String email,
                          @jakarta.validation.constraints.NotBlank @jakarta.validation.constraints.Pattern(regexp="[0-9+ ()-]{7,20}") String phone) {}

    @Transactional
    public OrganizerDTO updateContact(String login, Contact contact) {
        var organizer = organizers.findById(organizerId(login)).orElseThrow(this::denied);
        organizer.setContactEmail(contact.email().trim());
        organizer.setContactPhone(contact.phone().trim());
        organizer.setUpdatedAt(LocalDateTime.now(ZoneOffset.UTC));
        return selectOrganizer(login);
    }

    private Instant instant(LocalDateTime time) {
        return time == null ? null : time.toInstant(ZoneOffset.UTC);
    }

    public List<MemberRestrictionDTO> restrictionHistory(String login, Long id) {
        operator(login, "ADMIN");
        return restrictions.findByMemberIdOrderByStartsAtDesc(id).stream().map(r ->
                new MemberRestrictionDTO(r.getRestrictionId().toString(), id.toString(), r.getRestrictedBy().toString(),
                        r.getRestrictionType(), r.getReason(), instant(r.getStartsAt()), instant(r.getEndsAt()),
                        r.getReleasedBy() == null ? null : r.getReleasedBy().toString(), instant(r.getReleasedAt()),
                        r.getReleaseReason(), instant(r.getCreatedAt()), instant(r.getUpdatedAt()))).toList();
    }

    public record Show(String id, String title, String poster, String status, String reason,
                       String categoryId, String venueId, String description, String organizer, String venueName) {}
    public record Session(String id, String showId, Instant start, Instant end, Instant opens, Instant closes, String status,
                          long sold, long used, long cancelled, long sales) {}
    public record Option(String id, String name) {}
    public record Summary(List<Show> shows, List<Session> sessions, List<Option> categories, List<Option> venues,
                          long members, long transfers, long pendingSettlements, long refunded, List<DiscountService.Option> discountOptions) {}

    public Summary dashboard(String login, boolean admin) {
        if (admin) operator(login, "ADMIN");
        var visible = admin ? performances.findAll() : performances.findByOrganizerId(organizerId(login));
        var partners = organizers.findAllById(visible.stream().map(Performance::getOrganizerId).distinct().toList())
                .stream().collect(Collectors.toMap(o -> o.getOrganizerId(), o -> o.getOrganizerName()));
        var halls = venues.findAllById(visible.stream().map(Performance::getVenueId).distinct().toList())
                .stream().collect(Collectors.toMap(Venue::getVenueId, Venue::getVenueName));
        var shows = visible.stream().map(p -> new Show(p.getPerformanceId().toString(), p.getTitle(), p.getPosterPath(),
                p.getStatus(), p.getRejectionReason(), p.getCategoryId().toString(), p.getVenueId().toString(), p.getDescription(), partners.get(p.getOrganizerId()),
                halls.get(p.getVenueId()))).toList();
        var times = sessions.findByPerformanceIdInOrderByStartsAtAsc(visible.stream().map(Performance::getPerformanceId).toList())
                .stream().filter(s -> !"DRAFT".equals(s.getStatus())).toList();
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
                    instant(s.getEndsAt()), instant(s.getBookingOpensAt()), instant(s.getBookingClosesAt()),
                    s.getStatus(), valid.size(),
                    valid.stream().filter(i -> admitted.contains(i.getReservationItemId())).count(),
                    all.stream().filter(i -> "CANCELLED".equals(i.getStatus())).count(),
                    valid.stream().mapToLong(i -> i.getFaceAmount() - i.getDiscountAmount()).sum());
        }).toList();
        return new Summary(shows, rows,
                categories.findByStatusOrderBySortOrderAscCategoryIdAsc("ACTIVE").stream().map(c -> new Option(c.getCategoryId().toString(), c.getCategoryName())).toList(),
                venues.findAllById(MAPPED_VENUES).stream().filter(this::available).map(v -> new Option(v.getVenueId().toString(), v.getVenueName())).toList(),
                admin ? members.count() : 0, admin ? orders.countByStatus("COMPLETED") : 0,
                admin ? settlements.countByStatusIn(List.of("PENDING","HELD","PROCESSING","FAILED")) : 0,
                admin ? refunds.findByStatus("COMPLETED").stream().mapToLong(r -> r.getAmount()).sum() : 0, DiscountService.OPTIONS);
    }

    public record Submission(String title, String categoryId, String venueId, String description,
                             List<DiscountService.Selection> discounts, List<Sale> sales) {}
    public record Price(String grade, Long amount) {}
    public record Sale(Instant start, Instant end, Instant opens, Instant closes, Instant cancel,
                       Integer limit, Map<String, Price> sections) {}

    private String section(Seat seat) {
        return seat.getFloorLabel() + "층 · " + seat.getSectionName();
    }

    // 주최자는 선택한 공연장의 실제 좌석 구역을 조회한다.
    public Map<String, Long> organizerSections(String login, Long venueId) {
        organizerId(login);
        venues.findById(venueId).filter(this::available).orElseThrow(this::denied);
        return seats.findByVenueIdAndStatusOrderBySeatIdAsc(venueId, "ACTIVE").stream()
                .collect(Collectors.groupingBy(this::section, TreeMap::new, Collectors.counting()));
    }

    // 제출된 판매 조건을 변경 없이 검토할 수 있도록 반환한다.
    public List<Sale> proposedSales(String login, Long id, boolean admin) {
        Long owner = admin ? null : organizerId(login);
        if (admin) operator(login, "ADMIN");
        var show = performances.findById(id).filter(p -> admin || owner.equals(p.getOrganizerId()))
                .orElseThrow(this::denied);
        return readSales(show);
    }

    private List<PerformanceSession> drafts(Long id) {
        var rows = sessions.findByPerformanceIdInOrderByStartsAtAsc(List.of(id));
        if (rows.stream().anyMatch(s -> !"DRAFT".equals(s.getStatus()))) throw denied();
        return rows;
    }

    private List<Sale> readSales(Performance show) {
        Long id = show.getPerformanceId();
        var rows = drafts(id);
        if (rows.isEmpty()) return List.of();
        var zones = seats.findByVenueIdAndStatusOrderBySeatIdAsc(show.getVenueId(), "ACTIVE").stream()
                .collect(Collectors.toMap(Seat::getSeatId, this::section));
        var names = grades.findByPerformanceIdAndStatusOrderBySortOrderAsc(id, "ACTIVE").stream()
                .collect(Collectors.toMap(SeatGrade::getGradeId, SeatGrade::getGradeName));
        var result = new ArrayList<Sale>();
        for (var row : rows) {
            var amounts = prices.findBySessionIdOrderByGradeIdAsc(row.getSessionId()).stream()
                    .collect(Collectors.toMap(SessionPrice::getGradeId, SessionPrice::getBaseAmount));
            var sections = new TreeMap<String, Price>();
            var assigned = sessionSeats.findBySessionIdOrderBySessionSeatIdAsc(row.getSessionId());
            if (assigned.size() != zones.size()) throw changedSeats();
            for (var seat : assigned) {
                String zone = zones.get(seat.getSeatId());
                if (zone == null || !"BLOCKED".equals(seat.getStatus())) throw changedSeats();
                var price = new Price(names.get(seat.getGradeId()), amounts.get(seat.getGradeId()));
                if (!price.equals(sections.getOrDefault(zone, price))) throw changedSeats();
                sections.put(zone, price);
            }
            result.add(new Sale(row.getStartsAt().toInstant(ZoneOffset.UTC), row.getEndsAt().toInstant(ZoneOffset.UTC),
                    row.getBookingOpensAt().toInstant(ZoneOffset.UTC), row.getBookingClosesAt().toInstant(ZoneOffset.UTC),
                    row.getCancelClosesAt().toInstant(ZoneOffset.UTC), row.getMaxTicketsPerMember(), sections));
        }
        return result;
    }

    private ResponseStatusException changedSeats() {
        return new ResponseStatusException(HttpStatus.CONFLICT, "공연장 좌석 구성을 다시 확인해 주세요.");
    }

    // 반려 건의 미판매 회차만 교체한다. 거래가 연결된 회차는 수정하지 않는다.
    private void removeDrafts(Long id) {
        var rows = drafts(id);
        if (rows.isEmpty()) return;
        if (!bookings.findBySessionIdIn(rows.stream().map(PerformanceSession::getSessionId).toList()).isEmpty())
            throw denied();
        for (var row : rows) {
            var assigned = sessionSeats.findBySessionIdOrderBySessionSeatIdAsc(row.getSessionId());
            if (assigned.stream().anyMatch(s -> !"BLOCKED".equals(s.getStatus()))) throw denied();
            sessionSeats.deleteBySessionId(row.getSessionId());
            prices.deleteBySessionId(row.getSessionId());
        }
        sessions.deleteAll(rows);
        sessions.flush();
        grades.deleteAll(grades.findByPerformanceIdAndStatusOrderBySortOrderAsc(id, "ACTIVE"));
        grades.flush();
    }

    private void validateSale(Performance show, Sale sale) {
        Long id = show.getPerformanceId();
        venues.findLockedByVenueId(show.getVenueId()).filter(this::available).orElseThrow(this::denied);
        var now = LocalDateTime.now(ZoneOffset.UTC);
        if (sale.start() == null || sale.end() == null || sale.opens() == null || sale.closes() == null
                || sale.cancel() == null || !sale.end().isAfter(sale.start())
                || !sale.closes().isAfter(now.toInstant(ZoneOffset.UTC)) || !sale.opens().isBefore(sale.closes())
                || sale.closes().isAfter(sale.start()) || sale.cancel().isBefore(sale.opens())
                || sale.cancel().isAfter(sale.start()) || sale.limit() == null || !List.of(1, 2).contains(sale.limit()))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "공연과 예매 기간, 취소 마감 및 구매 한도를 확인해 주세요.");
        var start = LocalDateTime.ofInstant(sale.start(), ZoneOffset.UTC);
        var end = LocalDateTime.ofInstant(sale.end(), ZoneOffset.UTC);
        var ids = performances.findByVenueId(show.getVenueId()).stream().map(Performance::getPerformanceId).toList();
        var times = sessions.findByPerformanceIdInOrderByStartsAtAsc(ids).stream()
                .filter(s -> !"DRAFT".equals(s.getStatus())).toList();
        if (times.stream().anyMatch(s -> (Objects.equals(id, s.getPerformanceId()) && start.equals(s.getStartsAt()))
                || (!"CANCELLED".equals(s.getStatus()) && start.isBefore(s.getEndsAt()) && end.isAfter(s.getStartsAt()))))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "해당 시간에 이미 등록된 회차가 있습니다.");

        var active = seats.findByVenueIdAndStatusOrderBySeatIdAsc(show.getVenueId(), "ACTIVE");
        var amounts = new LinkedHashMap<String, Long>();
        if (active.isEmpty() || sale.sections() == null
                || !sale.sections().keySet().equals(active.stream().map(this::section).collect(Collectors.toSet())))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "공연장 좌석 구성을 다시 확인해 주세요.");
        for (var price : sale.sections().values()) {
            if (price == null || price.grade() == null || price.grade().isBlank() || price.grade().length() > 50
                    || price.amount() == null || price.amount() < 0 || price.amount() > 999999999999L
                    || !amounts.getOrDefault(price.grade().strip(), price.amount()).equals(price.amount()))
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "같은 등급에는 동일한 가격을 입력해 주세요.");
            amounts.put(price.grade().strip(), price.amount());
        }

    }

    private void saveDraft(Performance show, Sale sale) {
        var id = show.getPerformanceId();
        var now = LocalDateTime.now(ZoneOffset.UTC);
        var start = LocalDateTime.ofInstant(sale.start(), ZoneOffset.UTC);
        var end = LocalDateTime.ofInstant(sale.end(), ZoneOffset.UTC);
        var active = seats.findByVenueIdAndStatusOrderBySeatIdAsc(show.getVenueId(), "ACTIVE");
        var amounts = new LinkedHashMap<String, Long>();
        sale.sections().values().forEach(p -> amounts.put(p.grade().strip(), p.amount()));

        var session = new PerformanceSession();
        session.setPerformanceId(id);
        session.setStartsAt(start);
        session.setEndsAt(end);
        session.setBookingOpensAt(LocalDateTime.ofInstant(sale.opens(), ZoneOffset.UTC));
        session.setBookingClosesAt(LocalDateTime.ofInstant(sale.closes(), ZoneOffset.UTC));
        session.setCancelClosesAt(LocalDateTime.ofInstant(sale.cancel(), ZoneOffset.UTC));
        session.setMaxTicketsPerMember(sale.limit());
        session.setStatus("DRAFT");
        session.setCreatedAt(now);
        session.setUpdatedAt(now);
        Long sessionId = sessions.save(session).getSessionId();

        var existing = grades.findByPerformanceIdAndStatusOrderBySortOrderAsc(id, "ACTIVE");
        var gradeIds = existing.stream().collect(Collectors.toMap(SeatGrade::getGradeName, SeatGrade::getGradeId));
        int sort = existing.stream().mapToInt(SeatGrade::getSortOrder).max().orElse(0);
        for (var name : amounts.keySet()) {
            if (!gradeIds.containsKey(name)) {
                var grade = new SeatGrade();
                grade.setPerformanceId(id);
                grade.setGradeName(name);
                grade.setSortOrder(++sort);
                grade.setStatus("ACTIVE");
                grade.setCreatedAt(now);
                grade.setUpdatedAt(now);
                gradeIds.put(name, grades.save(grade).getGradeId());
            }
            var price = new SessionPrice();
            price.setSessionId(sessionId);
            price.setGradeId(gradeIds.get(name));
            price.setBaseAmount(amounts.get(name));
            price.setCreatedAt(now);
            price.setUpdatedAt(now);
            prices.save(price);
        }
        for (var seat : active) {
            var row = new SessionSeat();
            row.setSessionId(sessionId);
            row.setSeatId(seat.getSeatId());
            row.setGradeId(gradeIds.get(sale.sections().get(section(seat)).grade().strip()));
            row.setStatus("BLOCKED");
            row.setCreatedAt(now);
            row.setUpdatedAt(now);
            sessionSeats.save(row);
        }
    }

    private void approveSales(Performance show) {
        venues.findLockedByVenueId(show.getVenueId()).filter(this::available).orElseThrow(this::denied);
        var submitted = readSales(show);
        if (submitted.isEmpty()) throw new ResponseStatusException(HttpStatus.CONFLICT,
                "판매 조건이 없는 기존 의뢰입니다. 반려 후 주최자가 다시 제출해야 합니다.");
        for (Sale sale : submitted) validateSale(show, sale);
        var rows = drafts(show.getPerformanceId());
        var now = LocalDateTime.now(ZoneOffset.UTC);
        for (var row : rows) {
            row.setStatus("OPEN");
            row.setUpdatedAt(now);
            for (var seat : sessionSeats.findBySessionIdOrderBySessionSeatIdAsc(row.getSessionId())) {
                seat.setStatus("AVAILABLE");
                seat.setUpdatedAt(now);
            }
        }
        createPolicies(show.getPerformanceId(), now, rows.get(rows.size()-1).getStartsAt());
    }

    private void createPolicies(Long id, LocalDateTime now, LocalDateTime start) {
        var policy = new CancellationPolicy();
        policy.setPerformanceId(id);
        policy.setPolicyVersion(1);
        policy.setEffectiveFrom(now);
        policy.setSameDayFree("Y");
        policy.setStatus("ACTIVE");
        policy.setCreatedAt(now);
        policy.setUpdatedAt(now);
        policies.save(policy);
        int[] days = {0, 1, 3, 7, 10};
        int[] rates = {90, 30, 20, 10, 0};
        for (int i = 0; i < days.length; i++) {
            var rule = new CancellationFeeRule();
            rule.setPolicyId(policy.getPolicyId());
            rule.setDaysBeforeMin(days[i]);
            rule.setDaysBeforeMax(i + 1 == days.length ? null : days[i + 1] - 1);
            rule.setFeeType("RATE");
            rule.setFeeRatePct(BigDecimal.valueOf(rates[i]));
            rule.setCreatedAt(now);
            rule.setUpdatedAt(now);
            rules.save(rule);
        }
        var transfer = new TransferPolicy();
        transfer.setPerformanceId(id);
        transfer.setPolicyVersion(1);
        transfer.setAllowFree("Y");
        transfer.setAllowPaid("Y");
        transfer.setAllowDesignated("Y");
        transfer.setMaxTransferCount(1);
        transfer.setOpensAt(now);
        transfer.setClosesAt(start);
        transfer.setReissueFeeAmount(0L);
        transfer.setBuyerFeeAmount(0L);
        transfer.setBuyerFeeRatePct(BigDecimal.TEN);
        transfer.setSellerFeeAmount(0L);
        transfer.setStatus("ACTIVE");
        transfer.setCreatedAt(now);
        transfer.setUpdatedAt(now);
        transfers.save(transfer);
    }

    // 승인된 공연은 재신청으로 덮어쓰지 않는다.
    @Transactional
    public String submit(String login, Long key, Submission request, MultipartFile file) {
        Long owner = organizerId(login);
        var row = key == null ? new Performance() : performances.findLockedByPerformanceId(key)
                .filter(p -> owner.equals(p.getOrganizerId()) && List.of("DRAFT", "REJECTED").contains(p.getStatus()))
                .orElseThrow(this::denied);
        if (request.title() == null || request.title().isBlank() || request.title().length() > 200
                || (file == null && row.getPosterPath() == null)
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
        if (!venues.findById(row.getVenueId()).filter(this::available).isPresent()
                || categories.findById(row.getCategoryId()).filter(c -> "ACTIVE".equals(c.getStatus())).isEmpty()) throw denied();
        row.setDescription(request.description());
        row.setStatus("PENDING");
        row.setRejectionReason(null);
        row.setUpdatedAt(now);
        Long id = row.getPerformanceId();
        // 승인 전에는 실제 판매 회차를 만들지 않고 제출 조건만 보존한다.
        if (request.sales() == null || request.sales().isEmpty() || request.sales().size() > 30)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "회차를 1~30개 입력해 주세요.");
        for (int i = 0; i < request.sales().size(); i++) {
            Sale sale = request.sales().get(i);
            if (sale == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "회차를 확인해 주세요.");
            validateSale(row, sale);
            for (int j = 0; j < i; j++) {
                Sale other = request.sales().get(j);
                if (sale.start().isBefore(other.end()) && sale.end().isAfter(other.start()))
                    throw new ResponseStatusException(HttpStatus.CONFLICT, "제출 회차의 시간이 겹칩니다.");
            }
        }
        if (id != null) removeDrafts(id);
        if (file != null) row.setPosterPath(images.save("poster", file));
        id = performances.save(row).getPerformanceId();
        for (Sale sale : request.sales()) saveDraft(row, sale);
        discounts.replace(id, request.discounts() == null ? List.of() : request.discounts());
        return id.toString();
    }

    public List<DiscountService.Selection> discountList(String login, Long id, boolean admin) {
        if (admin) operator(login, "ADMIN");
        else {
            Long owner = organizerId(login);
            performances.findById(id).filter(p -> owner.equals(p.getOrganizerId())).orElseThrow(this::denied);
        }
        return discounts.selections(id);
    }

    @Transactional
    public void updateDiscounts(String login, Long id, List<DiscountService.Selection> choices) {
        Long owner = organizerId(login);
        performances.findLockedByPerformanceId(id)
                .filter(p -> owner.equals(p.getOrganizerId()) && "PUBLISHED".equals(p.getStatus()))
                .orElseThrow(this::denied);
        discounts.replace(id, choices);
    }

    @Transactional
    public void review(String login, Long key, String result, String reason, String expectedStatus) {
        operator(login, "ADMIN");
        // 반려 정정 중 주최자가 다시 제출한 의뢰는 새로 검토한다.
        String expected = expectedStatus == null ? "PENDING" : expectedStatus;
        var row = performances.findLockedByPerformanceId(key).orElseThrow(this::denied);
        if (!List.of("PENDING", "REJECTED").contains(expected) || !expected.equals(row.getStatus()))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "의뢰 상태가 변경되었습니다. 새로고침 후 다시 확인해 주세요.");
        if ("REJECTED".equals(result) && reason != null && !reason.isBlank() && reason.length() <= 500)
            row.setRejectionReason(reason);
        else if (!"PUBLISHED".equals(result))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "반려 사유를 확인해 주세요.");
        if ("PUBLISHED".equals(result) && venues.findById(row.getVenueId()).filter(this::available).isEmpty())
            throw new ResponseStatusException(HttpStatus.CONFLICT, "공연장 좌석 정보를 확인해 주세요.");
        if ("PUBLISHED".equals(result)) {
            approveSales(row);
            row.setRejectionReason(null);
        }
        row.setStatus(result);
        row.setUpdatedAt(LocalDateTime.now(ZoneOffset.UTC));
    }
}
