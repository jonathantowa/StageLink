package com.stagelink.api.community.dto;

import java.time.Instant;

// 관람후기 정보의 식별자는 문자열로 전달한다.
public record ReviewDTO(
        String reviewId,
        String ticketId,
        Integer rating,
        String title,
        String content,
        String status,
        Instant createdAt,
        Instant updatedAt
) {}
