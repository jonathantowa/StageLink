package com.stagelink.api.performance.repository;

import com.stagelink.api.performance.entity.DiscountRule;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface DiscountRuleRepository extends JpaRepository<DiscountRule, Long> {

    List<DiscountRule> findByPerformanceIdAndStatusOrderByDiscountIdAsc(Long performanceId, String status);

    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    java.util.Optional<DiscountRule> findLockedByDiscountId(Long discountId);

    // 공연별 유효 할인 정책 조회
    // 사용 기능: PerformanceService.selectDiscountRuleList()
    // discount_rule 테이블에서 performance_id와 status가 일치하고,
    // valid_from <= 현재 UTC 시각 < valid_until인 정책을 discount_id 오름차순으로 조회한다.
    // Service에서 validFrom과 validUntil 매개변수에 동일한 현재 UTC 시각을 전달한다.
    List<DiscountRule> findByPerformanceIdAndStatusAndValidFromLessThanEqualAndValidUntilGreaterThanOrderByDiscountIdAsc(
            Long performanceId, String status, LocalDateTime validFrom, LocalDateTime validUntil);
}
