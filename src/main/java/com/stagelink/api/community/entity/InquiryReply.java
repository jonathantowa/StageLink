package com.stagelink.api.community.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

// inquiry_reply 테이블의 답변 정보를 관리한다.
@Entity
@Table(name = "inquiry_reply")
@Getter
@Setter
@NoArgsConstructor
public class InquiryReply {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "reply_id")
    private Long replyId;

    @Column(name = "inquiry_id", nullable = false)
    private Long inquiryId;

    @Column(name = "author_id", nullable = false)
    private Long authorId;

    @Lob
    @Column(name = "content", nullable = false)
    private String content;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
}
