package com.stagelink.api.community.dto;

import java.time.Instant;

// 관심공연 정보의 식별자는 문자열로 전달한다.
public record WishlistDTO(
        String wishlistId,
        String performanceId,
        Instant createdAt
) {}
