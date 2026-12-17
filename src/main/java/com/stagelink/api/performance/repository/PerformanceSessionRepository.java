package com.stagelink.api.performance.repository;

import com.stagelink.api.performance.entity.PerformanceSession;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
public interface PerformanceSessionRepository extends JpaRepository<PerformanceSession, Long> {
    List<PerformanceSession> findByPerformanceIdAndStatusNotOrderByStartsAtAsc(Long performanceId, String status);
}