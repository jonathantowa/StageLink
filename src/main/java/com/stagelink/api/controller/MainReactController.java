package com.stagelink.api.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class MainReactController {

    @GetMapping({"/", "/admin", "/admin/**", "/organizer", "/organizer/**", "/ai"})
    public String home() {
        return "main/main_axiosreact";
    }
}