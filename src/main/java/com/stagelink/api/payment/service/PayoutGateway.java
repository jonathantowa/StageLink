package com.stagelink.api.payment.service;

// 지급 업체의 계좌 확인, 지급 요청 및 기존 요청 조회를 담당한다.
// 계좌 원문 대신 업체가 발급한 계좌 참조값을 저장한다.
public interface PayoutGateway {

    boolean isSimulation();

    String verify(String bank, String number, String holder);

    // 재처리 시 동일한 키의 지급 결과부터 확인한다.
    // 결과가 불명확하면 새 키로 지급하지 않는다.
    String payOrLookup(String accountReference, long amount, String key, boolean retry);
}
