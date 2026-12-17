package com.stagelink.api.reservation.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

// 특정 공연 회차에 배정된 판매 좌석과 해당 좌석의 판매 상태를 관리한다.
// 좌석 선점 및 예매 시 비관적 잠금을 사용하므로 @Version은 적용하지 않는다.
@Entity
@Table(name = "session_seat")
@Getter
@Setter
@NoArgsConstructor
public class SessionSeat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "session_seat_id")
    private Long sessionSeatId;

    @Column(name = "session_id", nullable = false)
    private Long sessionId;

    // seat 테이블의 물리적 좌석을 참조한다.
    // 동일 회차에 같은 물리적 좌석이 중복 배정되지 않도록 DB UNIQUE 제약조건을 적용한다.
    @Column(name = "seat_id", nullable = false)
    private Long seatId;

    // 회차 ID와 좌석 등급 ID의 조합으로 session_price 테이블을 복합 참조한다.
    // 해당 좌석에 적용될 판매 등급과 기본 판매가격을 연결한다.
    @Column(name = "grade_id", nullable = false)
    private Long gradeId;

    // 좌석 판매 상태: AVAILABLE(미판매·미선점), HELD(선점), SOLD(판매), BLOCKED(판매 제한)
    // 선점 회원 및 만료 시각은 reservation, reservation_item 테이블을 통해 관리한다.
    @Column(name = "status", nullable = false, length = 30)
    private String status;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}