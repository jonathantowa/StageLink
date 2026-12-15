package com.stagelink.api.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class MainReactController {

    @GetMapping("/")
    public String home() {
        return "main/main_axiosreact";
    }
}