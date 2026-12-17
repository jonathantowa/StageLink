package com.stagelink.api.performance.repository;

import com.stagelink.api.performance.entity.SeatGrade;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SeatGradeRepository extends JpaRepository<SeatGrade, Long> {

    // 공연별 활성 좌석 등급 조회
    // 사용 기능: PerformanceService.selectSeatGradeList()
    // seat_grade 테이블에서 performance_id와 status가 일치하는 등급을 sort_order 오름차순으로 조회한다.
    List<SeatGrade> findByPerformanceIdAndStatusOrderBySortOrderAsc(Long performanceId, String status);
}