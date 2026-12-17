package com.stagelink.api.cancellation.repository;

import com.stagelink.api.cancellation.entity.CancellationPolicy;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.Optional;

// cancellation_policy 테이블의 공연별 취소 정책 조회 및 데이터 변경을 담당한다.
// 예매 주문 생성 시 해당 공연에 적용되는 유효한 취소 정책을 확인하는 데 사용한다.
public interface CancellationPolicyRepository extends JpaRepository<CancellationPolicy, Long> {

    // 공연별 유효 취소 정책 중 최신 버전 조회
    // 사용 기능(예정): ReservationService.holdSeats()
    // cancellation_policy 테이블에서 performance_id와 status가 일치하고,
    // effective_from <= 현재 UTC 시각인 정책을 policy_version 내림차순으로 조회한다.
    // 조회 결과 중 첫 번째 정책을 반환하여 현재 적용 가능한 최신 버전을 선택한다.
    // Service에서 status에는 ACTIVE, now에는 현재 UTC 시각을 전달한다.
    // 조회된 policy_id는 reservation 테이블의 cancel_policy_id에 저장한다.
    // 다른 공연의 취소 정책이 예매 주문에 연결되는 것을 방지한다.
    // 유효한 취소 정책이 존재하지 않는 경우 Service에서 예매 주문 생성을 제한한다.
    Optional<CancellationPolicy> findFirstByPerformanceIdAndStatusAndEffectiveFromLessThanEqualOrderByPolicyVersionDesc(
            Long performanceId, String status, LocalDateTime now);
}