package com.stagelink.api.payment.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

// settlement 테이블의 공식 티켓 양도 판매자 정산 정보를 관리한다.
//
// 유료 양도 거래가 완료되면 판매자에게 지급할 금액을 기록한다.
// 구매자 수수료는 판매자 정산금액에 포함하지 않는다.
//
// 양도 주문당 하나의 정산 정보만 생성할 수 있다.
// 무료 양도는 정산 정보를 생성하지 않는다.
//
// 실제 판매자 계좌 송금과 정산 정보 생성은 구분한다.
@Entity
@Table(name = "settlement")
@Getter
@Setter
@NoArgsConstructor
public class Settlement {

    // 판매자 정산 정보의 기본키
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "settlement_id")
    private Long settlementId;

    // 정산의 근거가 되는 유료 양도 주문
    // 동일 양도 주문의 중복 정산을 방지한다.
    @Column(name = "transfer_order_id", nullable = false, unique = true)
    private Long transferOrderId;

    // 판매자에게 지급할 최종 정산금액
    // sale_amount - seller_fee_amount
    //
    // 현재 판매자 수수료 정책은 0원이다.
    // DB CHECK 제약조건에 따라 반드시 0원보다 커야 한다.
    @Column(name = "net_amount", nullable = false)
    private Long netAmount;

    // 판매자 정산 처리 상태
    //
    // PENDING: 정산 대기
    // HELD: 정산 보류
    // PAID: 정산 지급 완료
    // CANCELLED: 정산 취소
    @Column(name = "status", nullable = false, length = 30)
    private String status;

    // 판매자에게 정산금을 지급할 수 있는 시각
    // 실제 지급 완료 시각과 구분한다.
    @Column(name = "payable_at", nullable = false)
    private LocalDateTime payableAt;

    // 정산 보류 사유
    // HELD 상태에서만 값을 저장한다.
    @Column(name = "hold_reason", length = 500)
    private String holdReason;

    // 실제 판매자 정산금 지급 완료 시각
    // PAID 상태에서만 값을 저장한다.
    @Column(name = "paid_at")
    private LocalDateTime paidAt;

    // 판매자 정산 정보 생성 시각
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    // 판매자 정산 정보 최종 변경 시각
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @Column(name = "settlement_account_id", nullable = false)
    private Long settlementAccountId;

    @Column(name = "provider_payout_id", length = 150)
    private String providerPayoutId;

    @Column(name = "idempotency_key", nullable = false, length = 100)
    private String idempotencyKey;

    @Column(name = "failure_code", length = 50)
    private String failureCode;

    @Column(name = "retry_count", nullable = false)
    private Integer retryCount;

    @Column(name = "next_retry_at")
    private LocalDateTime nextRetryAt;
}
