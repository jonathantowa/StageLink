package com.stagelink.api.ticket.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class TicketReactController {

    // 모바일 티켓 목록 및 상세 화면의 직접 접근과 새로고침을 지원한다.
    // 실제 티켓 데이터와 소유권 검증은 TicketRestController에서 처리한다.
    @GetMapping({"/tickets", "/tickets/{ticketId}"})
    public String ticketView() {
        return "main/main_axiosreact";
    }
}