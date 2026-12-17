package com.stagelink.api.performance.controller;

import com.stagelink.api.performance.dto.*;
import com.stagelink.api.performance.service.PerformanceService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/performances")
@RequiredArgsConstructor
public class PerformanceRestController {

    private final PerformanceService performanceService;

    @GetMapping("/categories")
    public List<CategoryDTO> selectCategoryList() {
        return performanceService.selectCategoryList();
    }

    @GetMapping
    public List<PerformanceDTO> selectPerformanceList() {
        return performanceService.selectPerformanceList();
    }

    @GetMapping("/{performanceId}")
    public PerformanceDTO selectPerformance(@PathVariable Long performanceId) {
        return performanceService.selectPerformance(performanceId);
    }

    @GetMapping("/{performanceId}/venue")
    public VenueDTO selectVenue(@PathVariable Long performanceId) {
        return performanceService.selectVenue(performanceId);
    }

    @GetMapping("/{performanceId}/sessions")
    public List<PerformanceSessionDTO> selectSessionList(@PathVariable Long performanceId) {
        return performanceService.selectSessionList(performanceId);
    }
}