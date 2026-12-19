package com.stagelink.api.payment.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class SettlementAccountReactController {

    @GetMapping({"/settlements", "/settlements/account"})
    public String settlementView() {
        return "main/main_axiosreact";
    }
}
