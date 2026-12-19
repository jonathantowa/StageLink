package com.stagelink.api.community.repository;

import com.stagelink.api.community.entity.Inquiry;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

// 문의 정보를 조회하고 저장한다.
public interface InquiryRepository extends JpaRepository<Inquiry, Long> {

    List<Inquiry> findByMemberIdOrderByInquiryIdDesc(Long memberId);
}
