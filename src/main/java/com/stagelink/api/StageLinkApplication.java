package com.stagelink.api;

import com.security.config.SecurityConfig;
import com.stagelink.api.ticket.service.TicketAccessCodeService;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Profile;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Import;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
@Import(SecurityConfig.class)
public class StageLinkApplication {

    // H2 초기 데이터가 적재된 후 시연 티켓의 입장 인증정보를 발급한다.
    @Bean
    @Profile("h2")
    ApplicationRunner initializeDemoTickets(TicketAccessCodeService codes) {
        return args -> codes.initializeDemoCodes();
    }

    public static void main(String[] args) {
        SpringApplication.run(StageLinkApplication.class, args);
    }
}
