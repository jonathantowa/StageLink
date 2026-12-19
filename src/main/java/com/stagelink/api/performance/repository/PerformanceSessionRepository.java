package com.stagelink.api.performance.repository;

import com.stagelink.api.performance.entity.PerformanceSession;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
public interface PerformanceSessionRepository extends JpaRepository<PerformanceSession, Long> {
    List<PerformanceSession> findByPerformanceIdAndStatusNotOrderByStartsAtAsc(Long performanceId, String status);

    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    java.util.Optional<PerformanceSession> findLockedBySessionId(Long id);

    java.util.List<PerformanceSession> findByPerformanceIdInOrderByStartsAtAsc(java.util.List<Long> ids);
}
