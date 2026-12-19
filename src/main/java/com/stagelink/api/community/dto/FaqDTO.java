package com.stagelink.api.community.dto;

import java.time.Instant;

// FAQ 정보의 식별자는 문자열로 전달한다.
public record FaqDTO(
        String faqId,
        String categoryCode,
        String question,
        String answer,
        Integer sortOrder,
        String status,
        Instant createdAt,
        Instant updatedAt
) {}
