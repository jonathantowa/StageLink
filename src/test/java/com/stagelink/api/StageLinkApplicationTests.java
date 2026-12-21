package com.stagelink.api;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

import static org.junit.jupiter.api.Assertions.assertEquals;

class StageLinkApplicationTests extends H2IntegrationTest {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void contextLoads() {
        assertEquals("뮤지컬", jdbcTemplate.queryForObject(
                "SELECT category_name FROM category WHERE category_code = 'MUSICAL'", String.class));
    }

}
