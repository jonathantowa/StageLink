package com.stagelink.api.community.repository;

import com.stagelink.api.community.entity.Faq;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

// FAQ 정보를 조회하고 저장한다.
public interface FaqRepository extends JpaRepository<Faq, Long> {

    List<Faq> findByStatusOrderBySortOrderAsc(String status);
}
