package com.stagelink.api.performance.repository;

import com.stagelink.api.performance.entity.Seat;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SeatRepository extends JpaRepository<Seat, Long> {

    boolean existsByVenueIdAndStatus(Long venueId, String status);

    // 공연장별 활성 물리 좌석 조회
    // 사용 기능: PerformanceService.selectSeatList()
    // seat 테이블에서 venue_id와 status가 일치하는 좌석을 seat_id 오름차순으로 조회한다.
    List<Seat> findByVenueIdAndStatusOrderBySeatIdAsc(Long venueId, String status);
}
