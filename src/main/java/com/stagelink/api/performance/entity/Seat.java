package com.stagelink.api.performance.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "seat")
@Getter
@Setter
@NoArgsConstructor
public class Seat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "seat_id")
    private Long seatId;

    @Column(name = "venue_id", nullable = false)
    private Long venueId;

    // 공연장, 층, 구역, 열, 좌석 번호의 조합으로 물리적 좌석을 구분한다.
    @Column(name = "floor_label", nullable = false, length = 20)
    private String floorLabel;

    @Column(name = "section_name", nullable = false, length = 50)
    private String sectionName;

    @Column(name = "row_label", nullable = false, length = 10)
    private String rowLabel;

    // 공연장별 문자 및 숫자 혼합 좌석 번호를 허용하기 위해 문자열로 관리한다.
    @Column(name = "seat_number", nullable = false, length = 10)
    private String seatNumber;

    // 물리적 좌석의 활성 상태(ACTIVE, INACTIVE)이며 회차별 판매 상태와 구분한다.
    @Column(name = "status", nullable = false, length = 30)
    private String status;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}