package com.stagelink.api.community.repository;

import com.stagelink.api.community.entity.Promotion;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

// 프로모션 정보를 조회하고 저장한다.
public interface PromotionRepository extends JpaRepository<Promotion, Long> {

    List<Promotion> findByStatusOrderByPromotionIdDesc(String status);
}
