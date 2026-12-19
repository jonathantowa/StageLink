package com.stagelink.api.community.repository;

import com.stagelink.api.community.entity.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

// 관람후기 정보를 조회하고 저장한다.
public interface ReviewRepository extends JpaRepository<Review, Long> {

    Optional<Review> findByTicketId(Long ticketId);
    List<Review> findByTicketIdInAndStatus(List<Long> ids, String status);
}
