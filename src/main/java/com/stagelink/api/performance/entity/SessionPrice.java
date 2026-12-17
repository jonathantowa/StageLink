package com.stagelink.api.performance.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "session_price")
@Getter
@Setter
@NoArgsConstructor
public class SessionPrice {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "price_id")
    private Long priceId;

    // 회차 ID와 좌석 등급 ID의 조합으로 판매가격을 구분한다.
    // 해당 조합은 session_seat 테이블에서 복합 FK로 참조한다.
    @Column(name = "session_id", nullable = false)
    private Long sessionId;

    @Column(name = "grade_id", nullable = false)
    private Long gradeId;

    // 할인 및 예매수수료가 적용되기 전의 기본 판매가격
    // NUMBER(12,0) 타입의 금액을 원화 정수로 관리하기 위해 Long을 사용한다.
    @Column(name = "base_amount", nullable = false)
    private Long baseAmount;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}