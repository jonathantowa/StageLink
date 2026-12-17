package com.stagelink.api.performance.repository;

import com.stagelink.api.performance.entity.Venue;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VenueRepository extends JpaRepository<Venue, Long> {

}