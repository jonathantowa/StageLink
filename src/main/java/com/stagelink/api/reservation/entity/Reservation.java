package com.stagelink.api.reservation.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

// reservation 테이블의 예매 주문 정보를 관리한다.
// 좌석 선점부터 결제 확정, 취소 및 선점 만료까지의 주문 상태를 관리한다.
// 선점 회원과 만료 시각을 저장하여 회차별 좌석의 선점 소유 관계를 확인한다.
@Entity
@Table(name = "reservation")
@Getter
@Setter
@NoArgsConstructor
public class Reservation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "reservation_id")
    private Long reservationId;

    // 사용자에게 제공하는 고유 예매 번호
    @Column(name = "reservation_no", nullable = false, length = 40, unique = true)
    private String reservationNo;

    // member 테이블의 member_id와 연결되는 예매 회원
    @Column(name = "member_id", nullable = false)
    private Long memberId;

    // performance_session 테이블의 session_id와 연결되는 예매 회차
    @Column(name = "session_id", nullable = false)
    private Long sessionId;

    // cancellation_policy 테이블의 policy_id와 연결된다.
    // 예매 시점에 적용된 취소 정책을 저장하여 이후 정책 변경과 구분한다.
    @Column(name = "cancel_policy_id", nullable = false)
    private Long cancelPolicyId;

    // 예매 주문 상태
    // PENDING: 선점 및 결제 대기, CONFIRMED: 예매 확정
    // PARTIALLY_CANCELLED: 부분 취소, CANCELLED: 전체 취소, EXPIRED: 선점 만료
    @Column(name = "status", nullable = false, length = 30)
    private String status;

    // 좌석 선점 만료 시각(UTC)
    // session_seat 테이블에는 만료 시각이 없으므로 예매 주문을 기준으로 관리한다.
    // 만료된 주문은 결제할 수 없으며 선점 좌석 복구 대상이 된다.
    @Column(name = "hold_expires_at", nullable = false)
    private LocalDateTime holdExpiresAt;

    // 결제 완료 후 예매가 확정된 시각(UTC)
    @Column(name = "confirmed_at")
    private LocalDateTime confirmedAt;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    // 동일 회원의 중복 예매 요청을 방지하기 위한 멱등성 키
    // DB의 member_id와 idempotency_key 복합 UNIQUE 제약을 이용한다.
    @Column(name = "idempotency_key", nullable = false, length = 100)
    private String idempotencyKey;
}