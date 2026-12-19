package com.stagelink.api.community.repository;

import com.stagelink.api.community.entity.Dispute;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

// 분쟁 정보를 조회하고 저장한다.
public interface DisputeRepository extends JpaRepository<Dispute, Long> {

    boolean existsByReporterIdAndStatusIn(Long reporterId, List<String> statuses);
    boolean existsByTransferOrderIdInAndStatusIn(List<Long> ids, List<String> statuses);
}
