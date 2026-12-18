package com.stagelink.api.payment.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

// payment 테이블의 결제 정보를 관리한다.
// 기존 예매 주문과 양도 주문에 대한 결제금액, 결제수단 및 처리 상태를 저장한다.
// 18회차에서는 기존 PENDING 예매 주문의 토스페이먼츠 테스트 카드 결제를 처리한다.
@Entity
@Table(name = "payment")
@Getter
@Setter
@NoArgsConstructor
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "payment_id")
    private Long paymentId;

    // StageLink에서 생성하는 고유 결제 주문번호
    // 토스페이먼츠 결제 요청 및 승인 시 orderId로 사용한다.
    @Column(name = "payment_no", nullable = false, unique = true, length = 40)
    private String paymentNo;

    // reservation 테이블의 reservation_id와 연결되는 예매 주문
    // 기존 좌석 선점 과정에서 생성된 PENDING 예매 주문을 사용한다.
    @Column(name = "reservation_id")
    private Long reservationId;

    // transfer_order 테이블의 transfer_order_id와 연결되는 양도 주문
    // 18회차 일반 예매 결제에서는 NULL로 관리한다.
    // DB CHECK 제약조건에 따라 reservation_id와 동시에 값을 가질 수 없다.
    @Column(name = "transfer_order_id")
    private Long transferOrderId;

    // member 테이블의 member_id와 연결되는 결제 회원
    // PaymentService에서 로그인 회원의 결제 소유권을 검증할 때 사용한다.
    @Column(name = "payer_member_id", nullable = false)
    private Long payerMemberId;

    // 결제수단: CARD, ACCOUNT_TRANSFER, MOBILE
    // 18회차에서는 토스페이먼츠 테스트 카드 결제인 CARD만 허용한다.
    @Column(name = "payment_method", nullable = false, length = 30)
    private String paymentMethod;

    // 서버에서 확정한 최종 결제금액
    // reservation_item의 face_amount - discount_amount + booking_fee_amount를 합산한다.
    // 토스페이먼츠 승인 요청 및 응답 금액과 일치하는지 검증할 때 사용한다.
    @Column(name = "amount", nullable = false)
    private Long amount;

    // 결제 상태
    // PENDING: 결제 대기 또는 외부 승인 진행
    // APPROVED: 결제 승인 완료
    // FAILED: 결제 실패 확정
    // CANCELLED: 결제 취소 완료
    // DB의 조건부 UNIQUE 인덱스는 동일 예매의 PENDING 및 APPROVED 결제 중복을 방지한다.
    @Column(name = "status", nullable = false, length = 30)
    private String status;

    // 동일 결제 요청의 중복 처리를 방지하는 멱등성 키
    // payer_member_id와 idempotency_key의 복합 UNIQUE 제약조건을 활용한다.
    @Column(name = "idempotency_key", nullable = false, length = 100)
    private String idempotencyKey;

    // 토스페이먼츠에서 발급한 고유 결제 식별자인 paymentKey
    // PENDING 상태에서 NULL이면 승인 전이며, 값이 존재하면 승인 진행 또는 복구 대상이다.
    // 외부 승인 API 호출 전에 저장하여 중복 승인 및 선점 만료 경쟁을 방지한다.
    // 토스페이먼츠 paymentKey 최대 길이에 맞춰 200자로 관리한다.
    @Column(name = "provider_transaction_id", unique = true, length = 200)
    private String providerTransactionId;

    // 결제 실패 또는 처리 종료 사유를 나타내는 코드
    // 외부 API의 전체 오류 응답이나 인증정보는 저장하지 않는다.
    @Column(name = "failure_code", length = 50)
    private String failureCode;

    // 결제 승인 시각
    // DB CHECK 제약조건에 따라 APPROVED 상태에서만 값을 저장한다.
    @Column(name = "approved_at")
    private LocalDateTime approvedAt;

    // 결제 주문 생성 시각을 UTC 기준으로 저장한다.
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    // 결제 정보의 최종 변경 시각을 UTC 기준으로 저장한다.
    // 승인 진행 시각 및 미확정 결제의 복구 대상 판별에 활용한다.
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}