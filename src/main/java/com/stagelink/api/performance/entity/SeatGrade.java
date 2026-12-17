package com.stagelink.api.performance.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "seat_grade")
@Getter
@Setter
@NoArgsConstructor
public class SeatGrade {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "grade_id")
    private Long gradeId;

    // 좌석 등급은 공연장이 아닌 공연을 기준으로 관리한다.
    // 동일한 물리적 좌석이라도 공연에 따라 다른 판매 등급을 부여할 수 있다.
    @Column(name = "performance_id", nullable = false)
    private Long performanceId;

    // 동일 공연 내 좌석 등급명의 중복은 DB UNIQUE 제약조건으로 방지한다.
    @Column(name = "grade_name", nullable = false, length = 50)
    private String gradeName;

    // 화면에서 VIP석, R석, S석 등의 등급을 표시하는 순서
    @Column(name = "sort_order", nullable = false)
    private Integer sortOrder;

    @Column(name = "status", nullable = false, length = 30)
    private String status;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}