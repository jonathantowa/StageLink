package com.stagelink.api.community.dto;

import java.time.Instant;

// 대상공연 정보의 식별자는 문자열로 전달한다.
public record PromotionPerformanceDTO(
        String promotionPerformanceId,
        String promotionId,
        String performanceId,
        Instant createdAt
) {}
