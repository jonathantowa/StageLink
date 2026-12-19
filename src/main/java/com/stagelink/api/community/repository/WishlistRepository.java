package com.stagelink.api.community.repository;

import com.stagelink.api.community.entity.Wishlist;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

// 관심공연 정보를 조회하고 저장한다.
public interface WishlistRepository extends JpaRepository<Wishlist, Long> {

    Optional<Wishlist> findByMemberIdAndPerformanceId(Long memberId, Long performanceId);
    List<Wishlist> findByMemberIdOrderByCreatedAtDesc(Long memberId);
}
