package com.stagelink.api.community.dto;

import java.time.Instant;

// 문의 정보의 식별자는 문자열로 전달한다.
public record InquiryDTO(
        String inquiryId,
        String categoryCode,
        String reservationId,
        String transferOrderId,
        String title,
        String content,
        String status,
        Instant createdAt,
        Instant updatedAt
) {}
