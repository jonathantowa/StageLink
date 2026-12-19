package com.stagelink.api.community.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

// dispute 테이블의 분쟁 정보를 관리한다.
@Entity
@Table(name = "dispute")
@Getter
@Setter
@NoArgsConstructor
public class Dispute {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "dispute_id")
    private Long disputeId;

    @Column(name = "transfer_order_id", nullable = false)
    private Long transferOrderId;

    @Column(name = "reporter_id", nullable = false)
    private Long reporterId;

    @Column(name = "reason_code", nullable = false, length = 40)
    private String reasonCode;

    @Lob
    @Column(name = "content", nullable = false)
    private String content;

    @Column(name = "status", nullable = false, length = 30)
    private String status;

    @Column(name = "reviewer_id")
    private Long reviewerId;

    @Column(name = "resolution_detail", length = 1000)
    private String resolutionDetail;

    @Column(name = "cancellation_id")
    private Long cancellationId;

    @Column(name = "resolved_at")
    private LocalDateTime resolvedAt;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
