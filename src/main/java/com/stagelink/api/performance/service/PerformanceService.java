package com.stagelink.api.performance.service;

import com.stagelink.api.performance.dto.*;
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

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PerformanceService {

    private final PerformanceRepository performanceRepository;
    private final CategoryRepository categoryRepository;
    private final VenueRepository venueRepository;
    private final PerformanceSessionRepository performanceSessionRepository;

    // 활성 카테고리 목록 조회
    public List<CategoryDTO> selectCategoryList() {
        return categoryRepository.findByStatusOrderBySortOrderAscCategoryIdAsc("ACTIVE")
                .stream().map(this::toCategoryDTO).toList();
    }

    // 공개 공연 전체 조회
    public List<PerformanceDTO> selectPerformanceList() {
        return performanceRepository.findByStatusOrderByPerformanceIdAsc("PUBLISHED")
                .stream().map(this::toDTO).toList();
    }

    // 공개 공연 상세 조회
    public PerformanceDTO selectPerformance(Long performanceId) {
        return toDTO(findPublishedPerformance(performanceId));
    }

    // 공개 공연의 공연장 조회
    public VenueDTO selectVenue(Long performanceId) {
        Performance performance = findPublishedPerformance(performanceId);
        return toVenueDTO(venueRepository.findById(performance.getVenueId()).orElseThrow());
    }

    // 공개 공연의 공개 회차 조회
    public List<PerformanceSessionDTO> selectSessionList(Long performanceId) {
        findPublishedPerformance(performanceId);
        return findSessions(performanceId);
    }

    private Performance findPublishedPerformance(Long performanceId) {
        return performanceRepository.findByPerformanceIdAndStatus(performanceId, "PUBLISHED")
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "공연을 찾을 수 없습니다."));
    }

    private List<PerformanceSessionDTO> findSessions(Long performanceId) {
        return performanceSessionRepository.findByPerformanceIdAndStatusNotOrderByStartsAtAsc(performanceId, "DRAFT")
                .stream().map(this::toSessionDTO).toList();
    }

    private PerformanceDTO toDTO(Performance performance) {
        Category category = categoryRepository.findById(performance.getCategoryId()).orElseThrow();
        Venue venue = venueRepository.findById(performance.getVenueId()).orElseThrow();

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
        dto.setPosterUrl(performance.getPosterUrl());
        dto.setDescription(performance.getDescription());
        dto.setStatus(performance.getStatus());
        dto.setVenue(toVenueDTO(venue));
        dto.setSessions(findSessions(performance.getPerformanceId()));
        return dto;
    }

    private CategoryDTO toCategoryDTO(Category category) {
        CategoryDTO dto = new CategoryDTO();
        dto.setCategoryId(category.getCategoryId().toString());
        dto.setCategoryCode(category.getCategoryCode());
        dto.setCategoryName(category.getCategoryName());
        dto.setSortOrder(category.getSortOrder());
        dto.setStatus(category.getStatus());
        return dto;
    }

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

    private String toUtcString(LocalDateTime value) {
        return value.toInstant(ZoneOffset.UTC).toString();
    }
}