package com.stagelink.api.member.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class MemberReactController {

    @GetMapping("/signup")
    public String memberInsertView() {
        return "main/main_axiosreact";
    }
}