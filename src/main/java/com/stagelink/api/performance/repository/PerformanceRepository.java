package com.stagelink.api.performance.repository;

import com.stagelink.api.performance.entity.Performance;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
public interface PerformanceRepository extends JpaRepository<Performance, Long> {
    List<Performance> findByVenueId(Long venueId);

    List<Performance> findByStatusOrderByPerformanceIdAsc(String status);

    Optional<Performance> findByPerformanceIdAndStatus(Long performanceId, String status);

    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    java.util.Optional<Performance> findLockedByPerformanceId(Long id);

    java.util.List<Performance> findByOrganizerId(Long organizerId);
}
