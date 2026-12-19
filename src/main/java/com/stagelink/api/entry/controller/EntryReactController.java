package com.stagelink.api.entry.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class EntryReactController {

    @GetMapping({"/entry", "/entry/**"})
    public String view() {
        return "main/main_axiosreact";
    }
}
