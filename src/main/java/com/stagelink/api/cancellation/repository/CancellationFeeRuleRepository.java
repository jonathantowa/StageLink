package com.stagelink.api.cancellation.repository;

import com.stagelink.api.cancellation.entity.CancellationFeeRule;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

// cancellation_fee_rule 테이블의 기간별 취소 수수료 규칙을 조회한다.
// 현재 취소 수수료, 다음 수수료 변경 구간 및 예상 환불액 계산에 사용한다.
public interface CancellationFeeRuleRepository
        extends JpaRepository<CancellationFeeRule, Long> {

    // policy_id를 조건으로 해당 취소 정책의 전체 수수료 규칙을 조회한다.
    // days_before_min 내림차순으로 정렬한다.
    // CancellationService의 현재 및 다음 취소 수수료 계산에서 사용한다.
    List<CancellationFeeRule> findByPolicyIdOrderByDaysBeforeMinDesc(
            Long policyId
    );
}