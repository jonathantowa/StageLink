package com.stagelink.api.community.dto;

import java.time.Instant;

// 답변 정보의 식별자는 문자열로 전달한다.
public record InquiryReplyDTO(
        String replyId,
        String inquiryId,
        String content,
        Instant createdAt
) {}
