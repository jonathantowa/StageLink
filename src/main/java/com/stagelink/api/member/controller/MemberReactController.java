package com.stagelink.api.member.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class MemberReactController {

    // 회원가입 화면
    @GetMapping("/signup")
    public String memberInsertView() {

        return "main/main_axiosreact";
    }

    // 회원정보 조회 화면
    @GetMapping("/member")
    public String memberDetailView() {

        return "main/main_axiosreact";
    }

    // 회원정보 수정 화면
    @GetMapping("/member/edit")
    public String memberUpdateView() {

        return "main/main_axiosreact";
    }

    // 회원탈퇴 화면
    @GetMapping("/member/delete")
    public String memberDeleteView() {

        return "main/main_axiosreact";
    }
}