package com.stagelink.api.performance.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "performance")
@Getter
@Setter
@NoArgsConstructor
public class Performance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "performance_id")
    private Long performanceId;

    @Column(name = "organizer_id", nullable = false)
    private Long organizerId;

    @Column(name = "category_id", nullable = false)
    private Long categoryId;

    @Column(name = "venue_id", nullable = false)
    private Long venueId;

    @Column(name = "slug", nullable = false, unique = true, length = 100)
    private String slug;

    @Column(name = "title", nullable = false, length = 200)
    private String title;

    @Column(name = "subtitle", length = 200)
    private String subtitle;

    @Column(name = "running_minutes")
    private Integer runningMinutes;

    @Column(name = "intermission_minutes", nullable = false)
    private Integer intermissionMinutes;

    @Column(name = "min_age_months")
    private Integer minAgeMonths;

    @Lob
    @Column(name = "cast_description")
    private String castDescription;

    @Column(name = "poster_path", length = 1000)
    private String posterPath;

    @Lob
    @Column(name = "description")
    private String description;

    @Column(name = "status", nullable = false, length = 30)
    private String status;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    // 관리자 반려 시 주최자가 확인할 사유
    @Column(name = "rejection_reason", length = 500)
    private String rejectionReason;
}
