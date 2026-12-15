package com.stagelink.api;

import com.security.config.SecurityConfig;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Import;

@SpringBootApplication
@Import(SecurityConfig.class)
public class StageLinkApplication {

    public static void main(String[] args) {
        SpringApplication.run(StageLinkApplication.class, args);
    }
}