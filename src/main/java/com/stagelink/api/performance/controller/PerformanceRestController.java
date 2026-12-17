package com.stagelink.api.performance.controller;

import com.stagelink.api.performance.dto.*;
import com.stagelink.api.performance.service.PerformanceService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// 공연, 공연장, 회차, 좌석, 가격 및 할인 정책 관련 REST API 요청을 처리한다.
@RestController
@RequestMapping("/api/performances")
@RequiredArgsConstructor
public class PerformanceRestController {

    private final PerformanceService performanceService;


    // ==================================================
    // 1. 공연 및 공연장 조회
    // ==================================================

    // 활성 카테고리 목록 조회
    // GET /api/performances/categories
    // PerformanceService.selectCategoryList()를 호출하여 활성 카테고리 목록을 반환한다.
    // 사용 화면: 메인 페이지 및 공연 목록 페이지의 장르 분류
    @GetMapping("/categories")
    public List<CategoryDTO> selectCategoryList() {
        return performanceService.selectCategoryList();
    }

    // 공개 공연 전체 조회
    // GET /api/performances
    // PerformanceService.selectPerformanceList()를 호출하여 공개 공연 목록을 반환한다.
    // 사용 화면: 메인 페이지 및 공연 목록 페이지
    @GetMapping
    public List<PerformanceDTO> selectPerformanceList() {
        return performanceService.selectPerformanceList();
    }

    // 공개 공연 상세 조회
    // GET /api/performances/{performanceId}
    // PerformanceService.selectPerformance()를 호출하여 선택한 공연의 상세정보를 반환한다.
    // 사용 화면: 공연 상세 페이지
    @GetMapping("/{performanceId}")
    public PerformanceDTO selectPerformance(@PathVariable Long performanceId) {
        return performanceService.selectPerformance(performanceId);
    }

    // 공연장 정보 조회
    // GET /api/performances/{performanceId}/venue
    // PerformanceService.selectVenue()를 호출하여 해당 공연의 공연장 정보를 반환한다.
    // 사용 화면: 공연 상세 페이지의 공연장 위치 및 안내 정보
    @GetMapping("/{performanceId}/venue")
    public VenueDTO selectVenue(@PathVariable Long performanceId) {
        return performanceService.selectVenue(performanceId);
    }

    // 공연 회차 목록 조회
    // GET /api/performances/{performanceId}/sessions
    // PerformanceService.selectSessionList()를 호출하여 공개 대상 회차 목록을 반환한다.
    // 사용 화면: 공연 상세 페이지의 공연 날짜 및 회차 선택
    @GetMapping("/{performanceId}/sessions")
    public List<PerformanceSessionDTO> selectSessionList(@PathVariable Long performanceId) {
        return performanceService.selectSessionList(performanceId);
    }


    // ==================================================
    // 2. 좌석, 등급, 가격 및 할인 정책 조회
    // ==================================================

    // 공연장 물리적 좌석 조회
    // GET /api/performances/{performanceId}/venue/seats
    // PerformanceService.selectSeatList()를 호출하여 공연장의 활성 좌석 정보를 반환한다.
    // 연동 대상 화면: 공연장 좌석 배치 및 예매 좌석 선택 페이지
    @GetMapping("/{performanceId}/venue/seats")
    public List<SeatDTO> selectSeatList(@PathVariable Long performanceId) {
        return performanceService.selectSeatList(performanceId);
    }

    // 공연별 좌석 등급 조회
    // GET /api/performances/{performanceId}/grades
    // PerformanceService.selectSeatGradeList()를 호출하여 공연의 활성 좌석 등급을 반환한다.
    // 연동 대상 화면: 공연 상세 및 예매 좌석 선택 페이지의 등급 안내
    @GetMapping("/{performanceId}/grades")
    public List<SeatGradeDTO> selectSeatGradeList(@PathVariable Long performanceId) {
        return performanceService.selectSeatGradeList(performanceId);
    }

    // 회차별 좌석 등급 및 판매가격 조회
    // GET /api/performances/{performanceId}/sessions/{sessionId}/prices
    // PerformanceService.selectSessionPriceList()를 호출하여 회차별 등급 및 기본 판매가격을 반환한다.
    // 연동 대상 화면: 공연 상세 및 예매 좌석 선택 페이지의 가격 안내
    @GetMapping("/{performanceId}/sessions/{sessionId}/prices")
    public List<SessionPriceDTO> selectSessionPriceList(@PathVariable Long performanceId, @PathVariable Long sessionId) {
        return performanceService.selectSessionPriceList(performanceId, sessionId);
    }

    // 공연별 유효 할인 정책 조회
    // GET /api/performances/{performanceId}/discounts
    // PerformanceService.selectDiscountRuleList()를 호출하여 현재 적용 가능한 할인 정책을 반환한다.
    // 연동 대상 화면: 공연 상세 페이지의 할인 안내 및 예매 할인 선택 화면
    @GetMapping("/{performanceId}/discounts")
    public List<DiscountRuleDTO> selectDiscountRuleList(@PathVariable Long performanceId) {
        return performanceService.selectDiscountRuleList(performanceId);
    }
}