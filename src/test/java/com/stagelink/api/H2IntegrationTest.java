package com.stagelink.api;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import java.security.SecureRandom;
import java.util.Base64;

// 전체 시드 데이터는 한 번만 적재하고 실행 중인 서버와 인증 설정을 분리한다.
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:transfer_regression;MODE=Oracle;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE",
        "transfer.mail.enabled=false",
        "toss.payments.secret-key=test_sk_offline_only"
})
@ActiveProfiles("h2")
abstract class H2IntegrationTest {

    @DynamicPropertySource
    static void ticketKey(DynamicPropertyRegistry registry) {
        byte[] key = new byte[32];
        new SecureRandom().nextBytes(key);
        String encoded = Base64.getEncoder().encodeToString(key);
        registry.add("ticket.access.secret-key", () -> encoded);
    }
}
