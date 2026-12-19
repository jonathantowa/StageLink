package com.stagelink.api.payment.service;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.util.UUID;

@Component
@Profile("h2")
public class MockPayoutGateway implements PayoutGateway {

    @Override
    public boolean isSimulation() {
        return true;
    }

    @Override
    public String verify(String bank, String number, String holder) {
        if (!"900000000001".equals(number)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "테스트 계좌를 확인할 수 없습니다.");
        }
        return "MOCK-" + UUID.randomUUID() + "-" + number.substring(8);
    }

    @Override
    public String payOrLookup(String accountReference, long amount, String key, boolean retry) {
        if (!accountReference.startsWith("MOCK-") || amount <= 0) {
            throw new IllegalStateException("모의 지급 조건을 확인해 주세요.");
        }
        return "MOCK-" + key;
    }
}
