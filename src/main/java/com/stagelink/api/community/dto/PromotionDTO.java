package com.stagelink.api.community.dto;

import java.time.Instant;

// 프로모션 정보의 식별자는 문자열로 전달한다.
public record PromotionDTO(
        String promotionId,
        String promotionType,
        String title,
        String content,
        String imageUrl,
        Instant startsAt,
        Instant endsAt,
        String status,
        Instant createdAt,
        Instant updatedAt
) {}
