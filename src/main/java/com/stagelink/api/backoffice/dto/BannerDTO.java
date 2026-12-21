package com.stagelink.api.backoffice.dto;

import java.time.Instant;

// 배너 정보의 식별자는 문자열로 전달한다.
public record BannerDTO(
        String bannerId,
        String title,
        String imagePath,
        String linkPath,
        Integer sortOrder,
        Instant startsAt,
        Instant endsAt,
        String status,
        Instant createdAt,
        Instant updatedAt
) {}
