package com.stagelink.api.member.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class MemberReactController {

    // 회원관리 React 화면 실행
    @GetMapping({
            "/login",
            "/signup",
            "/member",
            "/member/edit",
            "/member/delete",
            "/member/favorites", "/member/reviews", "/member/inquiries",
            "/member/notifications/reservations", "/member/notifications/transfers",
            "/member/notices", "/member/faq", "/member/contact"
    })
    public String memberView() {
        return "member/member_axiosreact";
    }
}

