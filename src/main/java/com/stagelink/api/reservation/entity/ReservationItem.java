package com.stagelink.api.reservation.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

// reservation_item 테이블의 예매 상세 정보를 관리한다.
// 하나의 예매 주문에 포함된 개별 좌석, 판매가격, 할인금액 및 상태를 저장한다.
// reservation과 session_seat 사이의 연결 정보를 통해 좌석 선점 소유 관계를 관리한다.
@Entity
@Table(name = "reservation_item")
@Getter
@Setter
@NoArgsConstructor
public class ReservationItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "reservation_item_id")
    private Long reservationItemId;

    // reservation 테이블의 reservation_id와 연결되는 예매 주문
    @Column(name = "reservation_id", nullable = false)
    private Long reservationId;

    // session_seat 테이블의 session_seat_id와 연결되는 회차별 판매 좌석
    // 물리적 좌석인 seat_id가 아닌 실제 예매 대상 좌석을 저장한다.
    @Column(name = "session_seat_id", nullable = false)
    private Long sessionSeatId;

    // discount_rule 테이블의 discount_id와 연결되는 할인 정책
    // 할인 정책을 적용하지 않은 경우 NULL로 관리한다.
    @Column(name = "discount_id")
    private Long discountId;

    // 예매 시점의 좌석 기본 판매가격
    // session_price 테이블의 base_amount를 기준으로 저장한다.
    @Column(name = "face_amount", nullable = false)
    private Long faceAmount;

    // 해당 좌석에 적용된 할인금액
    @Column(name = "discount_amount", nullable = false)
    private Long discountAmount;

    // 해당 좌석에 적용된 예매 수수료
    @Column(name = "booking_fee_amount", nullable = false)
    private Long bookingFeeAmount;

    // 예매 상세 상태
    // PENDING: 선점 및 결제 대기, VALID: 예매 확정
    // CANCELLED: 취소, EXPIRED: 선점 만료
    // DB의 조건부 UNIQUE 인덱스는 PENDING과 VALID 상태의 동일 좌석 중복 등록을 방지한다.
    // 선점 만료 시 EXPIRED로 변경해야 해당 좌석의 신규 예매 상세 등록이 가능하다.
    @Column(name = "status", nullable = false, length = 30)
    private String status;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}