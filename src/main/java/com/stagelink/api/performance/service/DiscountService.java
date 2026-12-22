package com.stagelink.api.performance.service;

import com.stagelink.api.performance.entity.DiscountRule;
import com.stagelink.api.performance.repository.DiscountRuleRepository;
import com.stagelink.api.performance.repository.PerformanceSessionRepository;
import com.stagelink.api.reservation.entity.ReservationItem;
import com.stagelink.api.reservation.entity.Reservation;
import com.stagelink.api.reservation.repository.ReservationRepository;
import com.stagelink.api.reservation.repository.ReservationItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.*;
import java.util.*;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DiscountService {

    private final ReservationRepository reservations;
    private final ReservationItemRepository reservationItems;
    private final DiscountRuleRepository rules;
    private final PerformanceSessionRepository sessions;

    public record Option(String code, String name, int rate, boolean proof, int limit, boolean basic, boolean sessionOnly) {}
    public record Selection(String code, String sessionId, Instant start, Instant end) {}

    // 요율과 증빙 기준은 서버에서 관리한다. 기본 항목은 공연 전체에 고정한다.
    public static final List<Option> OPTIONS = List.of(
            new Option("DISABILITY", "장애인", 50, true, 2, true, false),
            new Option("VETERAN", "국가유공자", 50, true, 2, true, false),
            new Option("SENIOR", "경로", 30, true, 1, true, false),
            new Option("BASIC_LIVING", "기초생활수급자", 30, true, 1, true, false),
            new Option("EARLY", "조기예매", 20, false, 2, false, false),
            new Option("MATINEE", "마티네", 25, false, 2, false, true),
            new Option("PREVIEW", "프리뷰", 20, false, 2, false, true),
            new Option("FIXED", "정액 할인 5,000원", 0, false, 2, false, false),
            new Option("FLASH", "타임세일", 30, false, 2, false, false),
            new Option("RETURN", "재관람", 20, true, 1, false, false),
            new Option("STUDENT", "청소년·대학생", 30, true, 1, false, false),
            new Option("LOCAL", "지역 주민", 10, true, 1, false, false));

    private ResponseStatusException invalid() {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, "할인 항목과 적용 회차, 기간을 확인해 주세요.");
    }

    public List<Selection> selections(Long id) {
        return managed(id).stream().map(r -> new Selection(r.getDiscountCode(),
                Objects.toString(r.getSessionId(), null), r.getValidFrom().toInstant(ZoneOffset.UTC),
                r.getValidUntil().toInstant(ZoneOffset.UTC))).toList();
    }

    private List<DiscountRule> managed(Long id) {
        return rules.findByPerformanceIdAndStatusOrderByDiscountIdAsc(id, "ACTIVE").stream()
                .filter(r -> !"LEGACY".equals(r.getDiscountCode())).toList();
    }

    // 호출한 서비스에서 담당 공연을 잠근다. 기존 구매의 할인·증빙 조건은 수정하지 않는다.
    @Transactional
    public void replace(Long id, List<Selection> choices) {
        if (choices == null || choices.size() > 100) throw invalid();
        var now = LocalDateTime.now(ZoneOffset.UTC);
        var required = new HashSet<String>();
        var selections = new ArrayList<Selection>();
        for (var option : OPTIONS) {
            if (!option.basic()) continue;
            required.add(option.code());
            selections.add(new Selection(option.code(), null, Instant.parse("2000-01-01T00:00:00Z"),
                    Instant.parse("2099-12-31T00:00:00Z")));
        }
        for (var choice : choices) {
            if (choice == null) throw invalid();
            if (!required.contains(choice.code())) selections.add(choice);
        }
        var existing = new ArrayList<>(managed(id));
        var seen = new HashSet<String>();
        for (var choice : selections) {
            if (choice == null || choice.start() == null || choice.end() == null || !choice.start().isBefore(choice.end()))
                throw invalid();
            var option = OPTIONS.stream().filter(o -> o.code().equals(choice.code())).findFirst().orElseThrow(this::invalid);
            Long sessionId = null;
            if (choice.sessionId() != null) {
                if (!choice.sessionId().matches("[1-9][0-9]{0,17}")) throw invalid();
                sessionId = Long.valueOf(choice.sessionId());
                sessions.findById(sessionId).filter(s -> id.equals(s.getPerformanceId()) && !"CANCELLED".equals(s.getStatus()))
                        .orElseThrow(this::invalid);
            } else if (option.sessionOnly()) throw invalid();
            if (!seen.add(option.code() + ":" + sessionId)) throw invalid();
            var start = LocalDateTime.ofInstant(choice.start(), ZoneOffset.UTC);
            var end = LocalDateTime.ofInstant(choice.end(), ZoneOffset.UTC);
            var old = existing.stream().filter(r -> r.getDiscountCode().equals(option.code())
                    && Objects.equals(Objects.toString(r.getSessionId(), null), choice.sessionId())
                    && r.getValidFrom().equals(start) && r.getValidUntil().equals(end)).findFirst();
            if (old.isPresent()) {
                existing.remove(old.get());
                continue;
            }
            var row = new DiscountRule();
            row.setPerformanceId(id);
            row.setSessionId(sessionId);
            row.setDiscountCode(option.code());
            if ("FIXED".equals(option.code())) {
                row.setDiscountName(option.name());
                row.setDiscountType("FIXED");
                row.setFixedAmount(5000L);
            } else {
                row.setDiscountName(option.name() + " " + option.rate() + "%");
                row.setDiscountType("RATE");
                row.setRatePct(BigDecimal.valueOf(option.rate()));
            }
            row.setProofRequired(option.proof() ? "Y" : "N");
            row.setMaxQuantity(option.limit());
            row.setValidFrom(start);
            row.setValidUntil(end);
            row.setStatus("ACTIVE");
            row.setCreatedAt(now);
            row.setUpdatedAt(now);
            rules.save(row);
        }
        for (var old : existing) {
            old.setStatus("INACTIVE");
            old.setUpdatedAt(now);
        }
    }

    public boolean requiresProof(ReservationItem item) {
        return item.getDiscountId() != null && "Y".equals(rules.findById(item.getDiscountId()).orElseThrow().getProofRequired());
    }

    // 좌석 선점 금액은 유지하고 결제 요청 트랜잭션에서만 할인액을 확정한다.
    @Transactional
    public void apply(Reservation reservation, List<ReservationItem> items, Map<String, String> selected) {
        Long sessionId = reservation.getSessionId();
        var remaining = selected == null ? new HashMap<String, String>() : new HashMap<>(selected);
        var locked = new HashMap<Long, DiscountRule>();
        if (!remaining.isEmpty()) {
            Long show = sessions.findById(sessionId).orElseThrow(this::invalid).getPerformanceId();
            for (Long id : remaining.values().stream().map(Long::valueOf).distinct().sorted().toList()) {
                var rule = rules.findLockedByDiscountId(id).orElseThrow(this::invalid);
                if (!show.equals(rule.getPerformanceId()) || (rule.getSessionId() != null && !sessionId.equals(rule.getSessionId())))
                    throw invalid();
                locked.put(id, rule);
            }
        }
        var now = LocalDateTime.now(ZoneOffset.UTC);
        var counts = new HashMap<String, Integer>();
        // 결제 요청에서 회원 잠금을 획득한 뒤 같은 회차의 다른 예매도 합산한다.
        if (!locked.isEmpty()) {
            var others = reservations.findByMemberIdAndSessionIdAndStatusIn(reservation.getMemberId(), sessionId,
                    List.of("PENDING", "CONFIRMED", "PARTIALLY_CANCELLED")).stream()
                    .filter(r -> !reservation.getReservationId().equals(r.getReservationId()))
                    .filter(r -> !"PENDING".equals(r.getStatus()) || r.getHoldExpiresAt().isAfter(now))
                    .map(Reservation::getReservationId).toList();
            if (!others.isEmpty()) {
                for (var item : reservationItems.findByReservationIdIn(others)) {
                    if (item.getDiscountId() != null && List.of("VALID", "PENDING").contains(item.getStatus()))
                        counts.merge(rules.findById(item.getDiscountId()).orElseThrow().getDiscountCode(), 1, Integer::sum);
                }
            }
        }
        for (var item : items) {
            String value = remaining.remove(item.getReservationItemId().toString());
            if (value == null) {
                item.setDiscountId(null);
                item.setDiscountAmount(0L);
                continue;
            }
            var rule = locked.get(Long.valueOf(value));
            if (!"ACTIVE".equals(rule.getStatus()) || now.isBefore(rule.getValidFrom()) || !now.isBefore(rule.getValidUntil()))
                throw new ResponseStatusException(HttpStatus.CONFLICT, "할인 기간이나 정책이 변경되었습니다. 다시 확인해 주세요.");
            if (counts.merge(rule.getDiscountCode(), 1, Integer::sum) > rule.getMaxQuantity())
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, rule.getDiscountName() + " 적용 가능 매수를 초과했습니다.");
            long price = item.getFaceAmount();
            long discount = "RATE".equals(rule.getDiscountType())
                    ? rule.getRatePct().multiply(BigDecimal.valueOf(price)).movePointLeft(2).longValue() : rule.getFixedAmount();
            if (discount <= 0 || discount >= price) throw invalid();
            item.setDiscountId(rule.getDiscountId());
            item.setDiscountAmount(discount);
        }
        if (!remaining.isEmpty()) throw invalid();
    }
}
