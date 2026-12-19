package com.stagelink.api.community.repository;

import com.stagelink.api.community.entity.InquiryReply;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

// 답변 정보를 조회하고 저장한다.
public interface InquiryReplyRepository extends JpaRepository<InquiryReply, Long> {

    List<InquiryReply> findByInquiryIdOrderByReplyIdAsc(Long inquiryId);
}
