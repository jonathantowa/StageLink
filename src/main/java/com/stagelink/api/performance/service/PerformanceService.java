package com.stagelink.api.performance.service;

import com.stagelink.api.performance.dto.*;
import com.stagelink.api.cancellation.repository.CancellationPolicyRepository;
import com.stagelink.api.cancellation.repository.CancellationFeeRuleRepository;
import com.stagelink.api.transfer.repository.TransferPolicyRepository;
import com.stagelink.api.performance.entity.*;
import com.stagelink.api.performance.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.ArrayList;
import java.util.stream.Collectors;

// 공연, 공연장, 회차, 좌석, 가격 및 할인 정책 조회 업무를 담당한다.
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PerformanceService {

    private final PerformanceRepository performanceRepository;
    private final CategoryRepository categoryRepository;
    private final VenueRepository venueRepository;
    private final PerformanceSessionRepository performanceSessionRepository;
    private final SeatRepository seatRepository;
    private final SeatGradeRepository seatGradeRepository;
    private final SessionPriceRepository sessionPriceRepository;
    private final DiscountRuleRepository discountRuleRepository;
    private final CancellationPolicyRepository policies;
    private final CancellationFeeRuleRepository rules;
    private final TransferPolicyRepository transfers;


    // ==================================================
    // 1. 공연 및 공연장 조회
    // ==================================================

    // 활성 카테고리 목록 조회
    // category 테이블에서 ACTIVE 상태의 카테고리를 정렬 순서대로 조회한다.
    // 사용 화면: 메인 페이지, 공연 목록 페이지의 장르 분류 및 필터
    public List<CategoryDTO> selectCategoryList() {
        return categoryRepository.findByStatusOrderBySortOrderAscCategoryIdAsc("ACTIVE")
                .stream().map(this::toCategoryDTO).toList();
    }

    // 공개 공연 전체 조회
    // performance, category, venue, performance_session 테이블을 이용하여
    // 공개된 공연의 기본정보, 카테고리, 공연장 및 회차 정보를 반환한다.
    // 사용 화면: 메인 페이지, 공연 목록 페이지
    public List<PerformanceDTO> selectPerformanceList() {
        var performances = performanceRepository.findByStatusOrderByPerformanceIdAsc("PUBLISHED");
        if (performances.isEmpty()) return List.of();

        // 공연별 반복 조회를 줄이고 회차는 시작 시각순으로 유지한다.
        var categories = categoryRepository.findAllById(performances.stream().map(Performance::getCategoryId).distinct().toList())
                .stream().collect(Collectors.toMap(Category::getCategoryId, category -> category));
        var venues = venueRepository.findAllById(performances.stream().map(Performance::getVenueId).distinct().toList())
                .stream().collect(Collectors.toMap(Venue::getVenueId, venue -> venue));
        var byPerformance = performanceSessionRepository.findByPerformanceIdInOrderByStartsAtAsc(
                        performances.stream().map(Performance::getPerformanceId).toList()).stream()
                .filter(session -> !"DRAFT".equals(session.getStatus()))
                .collect(Collectors.groupingBy(PerformanceSession::getPerformanceId,
                        Collectors.mapping(this::toSessionDTO, Collectors.toList())));
        var shows = performances.stream().map(show -> toDTO(show, categories.get(show.getCategoryId()),
                venues.get(show.getVenueId()), byPerformance.getOrDefault(show.getPerformanceId(), List.of()))).toList();
        applyMinimumPrices(shows);
        return shows;
    }

    private void applyMinimumPrices(List<PerformanceDTO> shows) {
        // 회차마다 가격을 요청하지 않고 활성 등급의 최저 기본가를 함께 반환한다.
        var sessions = shows.stream().flatMap(show -> show.getSessions().stream())
                .filter(session -> "OPEN".equals(session.getStatus()))
                .collect(Collectors.toMap(session -> Long.valueOf(session.getSessionId()), session -> session));
        if (sessions.isEmpty()) return;

        var prices = sessionPriceRepository.findBySessionIdIn(List.copyOf(sessions.keySet()));
        var grades = seatGradeRepository.findAllById(prices.stream().map(SessionPrice::getGradeId).distinct().toList())
                .stream().filter(grade -> "ACTIVE".equals(grade.getStatus()))
                .collect(Collectors.toMap(SeatGrade::getGradeId, grade -> grade.getPerformanceId().toString()));
        for (var price : prices) {
            var session = sessions.get(price.getSessionId());
            if (!session.getPerformanceId().equals(grades.get(price.getGradeId()))) continue;
            Long lowest = session.getMinBaseAmount();
            if (lowest == null || price.getBaseAmount() < lowest) session.setMinBaseAmount(price.getBaseAmount());
        }
    }

    // 공개 공연 상세 조회
    // performance, category, venue, performance_session 테이블을 이용하여
    // 사용자가 선택한 공연의 상세정보를 반환한다.
    // 사용 화면: 공연 상세 페이지
    public PerformanceDTO selectPerformance(Long performanceId) {
        var performance = findPublishedPerformance(performanceId);
        var dto = toDTO(performance, categoryRepository.findById(performance.getCategoryId()).orElseThrow(),
                venueRepository.findById(performance.getVenueId()).orElseThrow(), findSessions(performanceId));
        // 상세 화면에서만 현재 예매에 적용되는 수수료 구간을 조회한다.
        var now = LocalDateTime.now(ZoneOffset.UTC);
        policies.findFirstByPerformanceIdAndStatusAndEffectiveFromLessThanEqualOrderByPolicyVersionDesc(
                performanceId, "ACTIVE", now).ifPresent(policy -> {
            dto.setSameDayFree("Y".equals(policy.getSameDayFree()));
            dto.setCancellationFees(rules.findByPolicyIdOrderByDaysBeforeMinDesc(policy.getPolicyId()).stream()
                    .map(r -> new PerformanceDTO.Fee(r.getDaysBeforeMin(), r.getDaysBeforeMax(),
                            r.getFeeRatePct(), r.getFeeFixedAmount())).toList());
        });
        transfers.findByPerformanceIdAndStatus(performanceId, "ACTIVE")
                .filter(p -> "Y".equals(p.getAllowFree()) || "Y".equals(p.getAllowPaid()))
                .ifPresent(p -> dto.setTransferLimit(Math.min(1, p.getMaxTransferCount())));
        return dto;
    }

    // 공연장 정보 조회
    // performance 테이블의 venue_id를 이용하여 venue 테이블의 공연장 정보를 조회한다.
    // 사용 화면: 공연 상세 페이지의 공연장 위치 및 안내 정보
    public VenueDTO selectVenue(Long performanceId) {
        Performance performance = findPublishedPerformance(performanceId);
        return toVenueDTO(venueRepository.findById(performance.getVenueId()).orElseThrow());
    }

    // 공연 회차 목록 조회
    // performance, performance_session 테이블을 이용하여 DRAFT 상태를 제외한 회차를 조회한다.
    // 사용 화면: 공연 상세 페이지의 공연 날짜 및 회차 선택
    public List<PerformanceSessionDTO> selectSessionList(Long performanceId) {
        findPublishedPerformance(performanceId);
        return findSessions(performanceId);
    }


    // ==================================================
    // 2. 좌석, 등급, 가격 및 할인 정책 조회
    // ==================================================

    // 공연장 물리적 좌석 조회
    // performance 테이블의 venue_id를 기준으로 seat 테이블의 활성 좌석을 조회한다.
    // 연동 대상 화면: 공연장 좌석 배치 및 예매 좌석 선택 페이지
    public List<SeatDTO> selectSeatList(Long performanceId) {
        Performance performance = findPublishedPerformance(performanceId);

        return seatRepository.findByVenueIdAndStatusOrderBySeatIdAsc(performance.getVenueId(), "ACTIVE")
                .stream().map(this::toSeatDTO).toList();
    }

    // 공연별 좌석 등급 조회
    // performance, seat_grade 테이블을 이용하여 공연의 활성 좌석 등급을 조회한다.
    // 연동 대상 화면: 공연 상세 페이지 및 예매 좌석 선택 페이지의 등급 안내
    public List<SeatGradeDTO> selectSeatGradeList(Long performanceId) {
        findPublishedPerformance(performanceId);

        return seatGradeRepository.findByPerformanceIdAndStatusOrderBySortOrderAsc(performanceId, "ACTIVE")
                .stream().map(this::toSeatGradeDTO).toList();
    }

    // 회차별 좌석 등급 및 판매가격 조회
    // performance, performance_session, session_price, seat_grade 테이블을 이용한다.
    // 공연과 회차의 일치 여부를 검증하고 활성 좌석 등급별 판매가격을 반환한다.
    // 연동 대상 화면: 공연 상세 페이지의 회차별 가격 및 예매 좌석 선택 페이지
    public List<SessionPriceDTO> selectSessionPriceList(Long performanceId, Long sessionId) {
        findPublishedPerformance(performanceId);
        PerformanceSession session = findNonDraftSession(sessionId);

        // 요청한 회차가 선택한 공연에 속하는지 검증한다.
        if (!performanceId.equals(session.getPerformanceId())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "해당 공연의 회차가 아닙니다.");
        }

        // session_price 테이블에서 해당 회차의 등급별 가격을 조회한다.
        List<SessionPrice> prices = sessionPriceRepository.findBySessionIdOrderByGradeIdAsc(sessionId);

        // seat_grade 테이블의 필요한 등급을 일괄 조회하고 Map으로 구성한다.
        // 등급별 반복적인 DB 조회를 방지하기 위해 grade_id를 Map의 키로 사용한다.
        Map<Long, SeatGrade> grades = seatGradeRepository.findAllById(
                        prices.stream().map(SessionPrice::getGradeId).distinct().toList())
                .stream().collect(Collectors.toMap(SeatGrade::getGradeId, grade -> grade));

        List<SessionPriceDTO> result = new ArrayList<>();

        // 회차별 가격에 좌석 등급 정보를 연결한다.
        for (SessionPrice price : prices) {
            SeatGrade grade = grades.get(price.getGradeId());

            // 좌석 등급의 존재 여부 및 공연 일치 여부를 검증한다.
            if (grade == null || !performanceId.equals(grade.getPerformanceId())) {
                throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "좌석 등급 정보가 올바르지 않습니다.");
            }

            // 활성 상태의 좌석 등급만 판매가격 조회 결과에 포함한다.
            if ("ACTIVE".equals(grade.getStatus())) {
                result.add(toSessionPriceDTO(price, grade));
            }
        }

        return result;
    }

    // 공연별 유효 할인 정책 조회
    // performance, discount_rule 테이블을 이용하여 현재 적용 가능한 할인 정책을 조회한다.
    // ACTIVE 상태이면서 현재 UTC 시각이 할인 적용 기간 내에 있는 정책만 반환한다.
    // 연동 대상 화면: 공연 상세 페이지의 할인 안내 및 예매 할인 선택 화면
    public List<DiscountRuleDTO> selectDiscountRuleList(Long performanceId) {
        findPublishedPerformance(performanceId);
        LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);

        return discountRuleRepository
                .findByPerformanceIdAndStatusAndValidFromLessThanEqualAndValidUntilGreaterThanOrderByDiscountIdAsc(
                        performanceId, "ACTIVE", now, now)
                .stream().map(this::toDiscountRuleDTO).toList();
    }


    // ==================================================
    // 3. 내부 데이터 조회 및 업무 검증
    // ==================================================

    // 공개 공연 존재 여부 검증 및 Entity 조회
    // performance 테이블에서 요청한 공연이 존재하고 PUBLISHED 상태인지 확인한다.
    // 공연이 존재하지 않거나 공개되지 않은 경우 HTTP 404를 반환한다.
    // 사용 기능: 공연 상세, 공연장, 회차, 좌석, 가격, 할인 조회 및 ReservationService
    public Performance findPublishedPerformance(Long performanceId) {
        return performanceRepository.findByPerformanceIdAndStatus(performanceId, "PUBLISHED")
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "공연을 찾을 수 없습니다."));
    }

    // 공개 대상 공연 회차 Entity 조회
    // performance_session 테이블에서 회차 ID로 조회하고 DRAFT 상태를 제외한다.
    // 회차가 존재하지 않거나 DRAFT 상태인 경우 HTTP 404를 반환한다.
    // 공연 공개 여부는 호출하는 메서드에서 별도로 검증한다.
    // 사용 기능: 회차별 가격 조회 및 ReservationService의 회차별 좌석 조회
    public PerformanceSession findNonDraftSession(Long sessionId) {
        return performanceSessionRepository.findById(sessionId)
                .filter(session -> !"DRAFT".equals(session.getStatus()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "공연 회차를 찾을 수 없습니다."));
    }

    // 공연별 회차 목록 내부 조회
    // performance_session 테이블에서 DRAFT 상태를 제외한 회차를 시작 시각순으로 조회한다.
    // 공연의 공개 여부는 호출하는 메서드에서 확인한 뒤 사용한다.
    // 사용 기능: 공연 목록, 공연 상세 및 회차 목록 조회
    private List<PerformanceSessionDTO> findSessions(Long performanceId) {
        return performanceSessionRepository.findByPerformanceIdAndStatusNotOrderByStartsAtAsc(performanceId, "DRAFT")
                .stream().map(this::toSessionDTO).toList();
    }


    // ==================================================
    // 4. 공연 관련 Entity → DTO 변환
    // ==================================================

    // 공연 Entity → DTO 변환
    // Performance Entity에 category, venue, performance_session 테이블의 관련 정보를 결합한다.
    // 공연 기본정보, 카테고리, 공연장 및 회차 목록을 하나의 DTO로 구성한다.
    // 사용 기능: 공연 목록 및 공연 상세 조회
    private PerformanceDTO toDTO(Performance performance, Category category, Venue venue,
                                 List<PerformanceSessionDTO> sessions) {

        PerformanceDTO dto = new PerformanceDTO();
        dto.setPerformanceId(performance.getPerformanceId().toString());
        dto.setOrganizerId(performance.getOrganizerId().toString());
        dto.setCategoryId(category.getCategoryId().toString());
        dto.setCategoryCode(category.getCategoryCode());
        dto.setCategoryName(category.getCategoryName());
        dto.setSlug(performance.getSlug());
        dto.setTitle(performance.getTitle());
        dto.setSubtitle(performance.getSubtitle());
        dto.setRunningMinutes(performance.getRunningMinutes());
        dto.setIntermissionMinutes(performance.getIntermissionMinutes());
        dto.setMinAgeMonths(performance.getMinAgeMonths());
        dto.setCastDescription(performance.getCastDescription());
        dto.setPosterPath(performance.getPosterPath());
        dto.setDescription(performance.getDescription());
        dto.setStatus(performance.getStatus());
        dto.setVenue(toVenueDTO(venue));
        dto.setSessions(sessions);
        return dto;
    }

    // 카테고리 Entity → DTO 변환
    // category 테이블에서 조회한 Category Entity의 장르 코드, 이름 및 정렬 정보를 전달한다.
    // 사용 기능: 카테고리 목록 조회
    private CategoryDTO toCategoryDTO(Category category) {
        CategoryDTO dto = new CategoryDTO();
        dto.setCategoryId(category.getCategoryId().toString());
        dto.setCategoryCode(category.getCategoryCode());
        dto.setCategoryName(category.getCategoryName());
        dto.setSortOrder(category.getSortOrder());
        dto.setStatus(category.getStatus());
        return dto;
    }

    // 공연장 Entity → DTO 변환
    // venue 테이블에서 조회한 Venue Entity의 공연장 이름, 지역, 주소 및 안내 정보를 전달한다.
    // 사용 기능: 공연 목록, 공연 상세 및 공연장 정보 조회
    private VenueDTO toVenueDTO(Venue venue) {
        VenueDTO dto = new VenueDTO();
        dto.setVenueId(venue.getVenueId().toString());
        dto.setVenueName(venue.getVenueName());
        dto.setRegionCode(venue.getRegionCode());
        dto.setAddress(venue.getAddress());
        dto.setContactPhone(venue.getContactPhone());
        dto.setDescription(venue.getDescription());
        return dto;
    }

    // 공연 회차 Entity → DTO 변환
    // performance_session 테이블에서 조회한 회차의 공연 시간, 예매 기간 및 취소 마감 정보를 전달한다.
    // DB의 UTC 시간은 ISO 8601 문자열로 변환하여 반환한다.
    // 사용 기능: 공연 목록, 공연 상세 및 회차 목록 조회
    private PerformanceSessionDTO toSessionDTO(PerformanceSession session) {
        PerformanceSessionDTO dto = new PerformanceSessionDTO();
        dto.setSessionId(session.getSessionId().toString());
        dto.setPerformanceId(session.getPerformanceId().toString());
        dto.setStartsAt(toUtcString(session.getStartsAt()));
        dto.setEndsAt(toUtcString(session.getEndsAt()));
        dto.setBookingOpensAt(toUtcString(session.getBookingOpensAt()));
        dto.setBookingClosesAt(toUtcString(session.getBookingClosesAt()));
        dto.setCancelClosesAt(toUtcString(session.getCancelClosesAt()));
        dto.setMaxTicketsPerMember(session.getMaxTicketsPerMember());
        dto.setStatus(session.getStatus());
        return dto;
    }


    // ==================================================
    // 5. 좌석, 등급, 가격 및 할인 Entity → DTO 변환
    // ==================================================

    // 물리적 좌석 Entity → DTO 변환
    // seat 테이블에서 조회한 좌석 ID, 공연장 ID, 층, 구역, 열 및 좌석 번호를 전달한다.
    // 사용 기능: 공연장 물리적 좌석 조회
    private SeatDTO toSeatDTO(Seat seat) {
        SeatDTO dto = new SeatDTO();

        dto.setSeatId(seat.getSeatId().toString());
        dto.setVenueId(seat.getVenueId().toString());
        dto.setFloorLabel(seat.getFloorLabel());
        dto.setSectionName(seat.getSectionName());
        dto.setRowLabel(seat.getRowLabel());
        dto.setSeatNumber(seat.getSeatNumber());
        dto.setStatus(seat.getStatus());

        return dto;
    }

    // 좌석 등급 Entity → DTO 변환
    // seat_grade 테이블에서 조회한 등급 ID, 공연 ID, 등급명 및 정렬 정보를 전달한다.
    // 사용 기능: 공연별 좌석 등급 조회
    private SeatGradeDTO toSeatGradeDTO(SeatGrade grade) {
        SeatGradeDTO dto = new SeatGradeDTO();

        dto.setGradeId(grade.getGradeId().toString());
        dto.setPerformanceId(grade.getPerformanceId().toString());
        dto.setGradeName(grade.getGradeName());
        dto.setSortOrder(grade.getSortOrder());
        dto.setStatus(grade.getStatus());

        return dto;
    }

    // 회차별 판매가격 Entity → DTO 변환
    // session_price 테이블의 판매가격과 seat_grade 테이블의 등급명을 결합한다.
    // 별도의 등급 조회 요청 없이 화면에서 등급명과 가격을 함께 표시할 수 있도록 구성한다.
    // 사용 기능: 회차별 좌석 등급 및 판매가격 조회
    private SessionPriceDTO toSessionPriceDTO(SessionPrice price, SeatGrade grade) {
        SessionPriceDTO dto = new SessionPriceDTO();

        dto.setPriceId(price.getPriceId().toString());
        dto.setSessionId(price.getSessionId().toString());
        dto.setGradeId(price.getGradeId().toString());
        dto.setGradeName(grade.getGradeName());
        dto.setBaseAmount(price.getBaseAmount());

        return dto;
    }

    // 할인 정책 Entity → DTO 변환
    // discount_rule 테이블에서 조회한 할인명, 할인 유형, 할인율, 할인금액 및 적용 기간을 전달한다.
    // 할인 시작 및 종료 시각은 UTC ISO 8601 문자열로 변환한다.
    // 사용 기능: 공연별 유효 할인 정책 조회
    private DiscountRuleDTO toDiscountRuleDTO(DiscountRule discount) {
        DiscountRuleDTO dto = new DiscountRuleDTO();

        dto.setDiscountId(discount.getDiscountId().toString());
        dto.setPerformanceId(discount.getPerformanceId().toString());
        dto.setSessionId(discount.getSessionId() == null ? null : discount.getSessionId().toString());
        dto.setDiscountCode(discount.getDiscountCode());
        dto.setProofRequired("Y".equals(discount.getProofRequired()));
        dto.setMaxQuantity(discount.getMaxQuantity());
        dto.setDiscountName(discount.getDiscountName());
        dto.setDiscountType(discount.getDiscountType());
        dto.setRatePct(discount.getRatePct());
        dto.setFixedAmount(discount.getFixedAmount());
        dto.setValidFrom(toUtcString(discount.getValidFrom()));
        dto.setValidUntil(toUtcString(discount.getValidUntil()));
        dto.setStatus(discount.getStatus());

        return dto;
    }


    // ==================================================
    // 6. 시간 데이터 변환
    // ==================================================

    // UTC 시간 문자열 변환
    // DB에서 UTC 기준으로 관리하는 LocalDateTime을 ISO 8601 문자열로 변환한다.
    // React에서는 반환된 UTC 시간을 Asia/Seoul 기준으로 변환하여 표시한다.
    // 사용 기능: 공연 회차 DTO 및 할인 정책 DTO 변환
    private String toUtcString(LocalDateTime value) {
        return value.toInstant(ZoneOffset.UTC).toString();
    }
}
