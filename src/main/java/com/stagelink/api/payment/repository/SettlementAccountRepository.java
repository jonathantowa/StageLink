package com.stagelink.api.payment.repository;

import com.stagelink.api.payment.entity.SettlementAccount;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.List;

public interface SettlementAccountRepository extends JpaRepository<SettlementAccount, Long> {

    Optional<SettlementAccount> findByMemberIdAndStatus(Long memberId, String status);

    List<SettlementAccount> findByMemberId(Long memberId);
}
