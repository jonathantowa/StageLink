package com.stagelink.api.transfer.repository;

import com.stagelink.api.transfer.entity.TransferPolicy;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

// transfer_policy 테이블의 공연별 공식 양도 정책을 조회한다.
public interface TransferPolicyRepository
        extends JpaRepository<TransferPolicy, Long> {

    // performance_id와 status를 조건으로 공연별 활성 양도 정책을 조회한다.
    // TransferService의 양도 사전 조회 및 매물 등록에서 사용한다.
    // DB의 활성 정책 유일성 제약에 따라 공연별 활성 정책은 하나만 존재한다.
    Optional<TransferPolicy> findByPerformanceIdAndStatus(
            Long performanceId,
            String status
    );
}