package com.stagelink.api.transfer.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

// transfer_policy 테이블의 공연별 공식 티켓 양도 정책을 관리한다.
// 양도 가능 여부, 양도 횟수, 양도 가능 기간 및 수수료 기준을 제공한다.
// 양도 매물 등록 시 해당 공연에 적용되는 활성 정책을 연결한다.
@Entity
@Table(name = "transfer_policy")
@Getter
@Setter
@NoArgsConstructor
public class TransferPolicy {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "policy_id")
    private Long policyId;

    // 정책 적용 대상 공연 ID
    @Column(name = "performance_id", nullable = false)
    private Long performanceId;

    // 동일 공연의 양도 정책 변경 이력을 구분하는 버전
    @Column(name = "policy_version", nullable = false)
    private Integer policyVersion;

    // 무료 양도 허용 여부(Y/N)
    @Column(name = "allow_free", nullable = false, length = 1)
    private String allowFree;

    // 유료 양도 허용 여부(Y/N)
    @Column(name = "allow_paid", nullable = false, length = 1)
    private String allowPaid;

    // 특정 회원을 대상으로 하는 지정 양도 허용 여부(Y/N)
    @Column(name = "allow_designated", nullable = false, length = 1)
    private String allowDesignated;

    // 티켓 한 장에 허용되는 최대 양도 완료 횟수
    @Column(name = "max_transfer_count", nullable = false)
    private Integer maxTransferCount;

    // 양도 가능 시작 시각(UTC)
    @Column(name = "opens_at", nullable = false)
    private LocalDateTime opensAt;

    // 정책상 최종 양도 가능 시각(UTC)
    @Column(name = "closes_at", nullable = false)
    private LocalDateTime closesAt;

    // 입장 인증정보 재발급 수수료
    // 신규 양도 정책에서는 0원을 적용한다.
    @Column(name = "reissue_fee_amount", nullable = false)
    private Long reissueFeeAmount;

    // 기존 구매자 정액 수수료
    // 신규 양도 정책에서는 0원을 적용한다.
    @Column(name = "buyer_fee_amount", nullable = false)
    private Long buyerFeeAmount;

    // 구매자 정률 수수료율(%)
    // 신규 양도 정책에서는 부가가치세 포함 10%를 적용한다.
    @Column(
            name = "buyer_fee_rate_pct",
            nullable = false,
            precision = 5,
            scale = 2
    )
    private BigDecimal buyerFeeRatePct;

    // 판매자 수수료
    // 신규 양도 정책에서는 0원을 적용한다.
    @Column(name = "seller_fee_amount", nullable = false)
    private Long sellerFeeAmount;

    // DRAFT: 작성 중, ACTIVE: 활성, RETIRED: 사용 종료
    @Column(name = "status", nullable = false, length = 30)
    private String status;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}