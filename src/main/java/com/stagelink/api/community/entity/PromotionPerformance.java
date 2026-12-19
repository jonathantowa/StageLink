package com.stagelink.api.community.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

// promotion_performance 테이블의 대상공연 정보를 관리한다.
@Entity
@Table(name = "promotion_performance")
@Getter
@Setter
@NoArgsConstructor
public class PromotionPerformance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "promotion_performance_id")
    private Long promotionPerformanceId;

    @Column(name = "promotion_id", nullable = false)
    private Long promotionId;

    @Column(name = "performance_id", nullable = false)
    private Long performanceId;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
}
