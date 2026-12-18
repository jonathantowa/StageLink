package com.stagelink.api.payment.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

// 토스페이먼츠 결제 인증 성공 및 실패 화면의 최초 진입을 처리한다.
// 실제 결제 승인 요청은 React에서 REST API를 호출하여 수행한다.
@Controller
public class PaymentReactController {

    // 토스 결제 인증 성공 및 실패 리다이렉트 경로
    // Thymeleaf를 통해 기존 React 애플리케이션을 실행한다.
    @GetMapping({
            "/payment/success",
            "/payment/fail"
    })
    public String paymentView() {
        return "main/main_axiosreact";
    }
}