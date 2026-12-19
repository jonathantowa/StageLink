package com.stagelink.api.community.dto;

import java.time.Instant;

// 공지사항 정보의 식별자는 문자열로 전달한다.
public record NoticeDTO(
        String noticeId,
        String performanceId,
        String sessionId,
        String title,
        String content,
        String status,
        Instant publishedAt,
        Instant createdAt,
        Instant updatedAt
) {}
