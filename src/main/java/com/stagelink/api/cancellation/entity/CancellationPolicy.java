package com.stagelink.api.cancellation.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

// cancellation_policy 테이블의 공연별 예매 취소 정책을 관리한다.
// 예매 주문 생성 시 해당 공연에 적용되는 유효한 취소 정책을 연결한다.
// 이후 예매 취소 및 환불 업무에서 예매 당시의 정책을 확인하는 데 사용한다.
@Entity
@Table(name = "cancellation_policy")
@Getter
@Setter
@NoArgsConstructor
public class CancellationPolicy {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "policy_id")
    private Long policyId;

    // performance 테이블의 performance_id와 연결되는 정책 적용 대상 공연
    @Column(name = "performance_id", nullable = false)
    private Long performanceId;

    // 동일 공연의 취소 정책 변경 이력을 구분하는 버전
    // 기존 예매 주문에 적용된 정책과 신규 정책을 구분한다.
    @Column(name = "policy_version", nullable = false)
    private Integer policyVersion;

    // 예매 당일 무료 취소 적용 여부(Y/N)
    @Column(name = "same_day_free", nullable = false, length = 1)
    private String sameDayFree;

    // 취소 정책의 효력 발생 시각(UTC)
    // ACTIVE 상태이면서 현재 시각 이전 또는 현재 시각에 효력이 발생한 정책을 사용한다.
    @Column(name = "effective_from", nullable = false)
    private LocalDateTime effectiveFrom;

    // 취소 정책 상태
    // DRAFT: 작성 중, ACTIVE: 활성, RETIRED: 사용 종료
    @Column(name = "status", nullable = false, length = 30)
    private String status;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}