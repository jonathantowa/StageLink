package com.stagelink.api.backoffice.repository;

import com.stagelink.api.backoffice.entity.Banner;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

// 배너 정보를 조회하고 저장한다.
public interface BannerRepository extends JpaRepository<Banner, Long> {

    List<Banner> findByStatusOrderBySortOrderAsc(String status);
}
