package com.stagelink.api.transfer.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

// transfer_order 테이블의 공식 티켓 양도 주문을 관리한다.
// 지정 양도 수락 대기 및 공개 양도 구매 주문을 저장한다.
// 주문 생성 당시의 판매금액과 수수료를 거래 스냅샷으로 보존한다.
@Entity
@Table(name = "transfer_order")
@Getter
@Setter
@NoArgsConstructor
public class TransferOrder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "transfer_order_id")
    private Long transferOrderId;

    // 외부 거래 식별에 사용하는 고유 주문번호
    @Column(name = "order_no", nullable = false, length = 40)
    private String orderNo;

    // 구매 대상 양도 매물 ID
    @Column(name = "listing_id", nullable = false)
    private Long listingId;

    // 양도 구매자 또는 지정 양도 대상 회원 ID
    @Column(name = "buyer_id", nullable = false)
    private Long buyerId;

    // 주문 생성 당시 확정된 양도 판매금액
    @Column(name = "sale_amount", nullable = false)
    private Long saleAmount;

    // 주문 생성 당시 계산된 구매자 수수료 금액
    @Column(name = "buyer_fee_amount", nullable = false)
    private Long buyerFeeAmount;

    // 주문 생성 당시 확정된 판매자 수수료 금액
    @Column(name = "seller_fee_amount", nullable = false)
    private Long sellerFeeAmount;

    // 주문 생성 당시 확정된 입장 인증정보 재발급 수수료
    @Column(name = "reissue_fee_amount", nullable = false)
    private Long reissueFeeAmount;

    // PENDING_ACCEPTANCE: 지정 양도 수락 대기
    // PENDING_PAYMENT: 결제 대기
    // PAID: 결제 완료
    // COMPLETED: 소유권 이전 완료
    // DECLINED: 지정 양도 거절
    // FAILED: 거래 실패
    // CANCELLED: 거래 취소
    // EXPIRED: 거래 기간 만료
    @Column(name = "status", nullable = false, length = 30)
    private String status;

    // 주문의 유효기간 종료 시각(UTC)
    @Column(name = "expires_at", nullable = false)
    private LocalDateTime expiresAt;

    // 지정 양도 수락 시각(UTC)
    @Column(name = "accepted_at")
    private LocalDateTime acceptedAt;

    // 티켓 소유권 이전 완료 시각(UTC)
    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    // 동일 구매자의 중복 양도 주문 생성을 방지하는 멱등성 식별자
    @Column(name = "idempotency_key", nullable = false, length = 100)
    private String idempotencyKey;

    @Column(name = "buyer_agreed_at")
    private LocalDateTime buyerAgreedAt;

    @Column(name = "buyer_terms_version", length = 30)
    private String buyerTermsVersion;
}
