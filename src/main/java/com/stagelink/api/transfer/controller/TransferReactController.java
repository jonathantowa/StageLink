package com.stagelink.api.transfer.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

// 공식 티켓 양도 관련 React 화면의 진입 경로를 관리한다.
//
// 브라우저 주소창을 통한 직접 접근과 새로고침을 지원한다.
// 실제 화면 구성 및 페이지 이동은 기존 React Router를 사용한다.
//
// 양도 데이터 조회 및 거래 상태 검증은
// TransferRestController와 TransferService에서 처리한다.
@Controller
public class TransferReactController {

    // 공식 티켓 양도 목록, 상세, 등록,
    // 거래 내역, 결제 및 주문 상세 화면의 진입 경로.
    @GetMapping({
            "/transfer",
            "/transfer/{listingId}",
            "/transfer/new",
            "/transfer/history",
            "/transfer/{listingId}/payment",
            "/transfer/orders/{transferOrderId}"
    })
    public String transferView() {

        return "main/main_axiosreact";
    }
}