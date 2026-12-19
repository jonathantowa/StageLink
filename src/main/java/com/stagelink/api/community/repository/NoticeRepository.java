package com.stagelink.api.community.repository;

import com.stagelink.api.community.entity.Notice;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

// 공지사항 정보를 조회하고 저장한다.
public interface NoticeRepository extends JpaRepository<Notice, Long> {

    List<Notice> findByStatusOrderByNoticeIdDesc(String status);
}
