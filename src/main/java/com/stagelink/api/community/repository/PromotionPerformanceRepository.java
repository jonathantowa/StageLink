package com.stagelink.api.community.repository;

import com.stagelink.api.community.entity.PromotionPerformance;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

// 대상공연 정보를 조회하고 저장한다.
public interface PromotionPerformanceRepository extends JpaRepository<PromotionPerformance, Long> {

    List<PromotionPerformance> findByPromotionId(Long promotionId);
    Optional<PromotionPerformance> findByPromotionIdAndPerformanceId(Long promotionId, Long performanceId);
}
