package com.stagelink.api.performance.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PerformanceReactController {

    @GetMapping({"/performances", "/performances/{performanceId}"})
    public String performanceView() {
        return "performance/performance_axiosreact";
    }
}