package com.stagelink.api.payment.service;

import com.stagelink.api.member.repository.MemberRepository;
import com.stagelink.api.notification.service.NotificationService;
import com.stagelink.api.payment.dto.SettlementDTO;
import com.stagelink.api.payment.entity.Settlement;
import com.stagelink.api.payment.entity.SettlementAccount;
import com.stagelink.api.payment.repository.SettlementAccountRepository;
import com.stagelink.api.payment.repository.SettlementRepository;
import com.stagelink.api.transfer.entity.TransferOrder;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class SettlementService {

    private final SettlementAccountService accountService;
    private final SettlementAccountRepository accounts;
    private final MemberRepository members;
    private final SettlementRepository settlements;
    private final NotificationService notices;
    private final PlatformTransactionManager transactionManager;
    private final Optional<PayoutGateway> gateway;

    // 양도 완료 트랜잭션에서 지급 대상 계좌와 금액을 확정한다.
    @Transactional
    public Long create(TransferOrder order, Long seller, LocalDateTime now) {
        SettlementAccount account = accountService.requireVerified(seller);
        Settlement s = new Settlement();
        s.setTransferOrderId(order.getTransferOrderId());
        s.setSettlementAccountId(account.getSettlementAccountId());
        s.setNetAmount(order.getSaleAmount() - order.getSellerFeeAmount());
        s.setIdempotencyKey("payout-" + order.getOrderNo());
        s.setStatus("PENDING");
        s.setPayableAt(now);
        s.setRetryCount(0);
        s.setNextRetryAt(now);
        s.setCreatedAt(now);
        s.setUpdatedAt(now);
        return settlements.save(s).getSettlementId();
    }

    @Scheduled(fixedDelay = 30000)
    public void recover() {
        for (Settlement s : settlements.findTop30ByNextRetryAtLessThanEqualOrderByNextRetryAtAsc(
                LocalDateTime.now(ZoneOffset.UTC))) {
            pay(s.getSettlementId());
        }
    }

    // 외부 호출 전후로 트랜잭션을 분리한다. 재시도 시 기존 키를 유지한다.
    public void pay(Long id) {
        if (gateway.isEmpty()) return;
        TransactionTemplate tx = new TransactionTemplate(transactionManager);
        tx.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
        Settlement request = tx.execute(status -> claim(id));
        if (request == null) return;
        SettlementAccount account = accounts.findById(request.getSettlementAccountId()).orElseThrow();
        String result;
        try {
            result = gateway.get().payOrLookup(account.getAccountNumber(), request.getNetAmount(),
                    request.getIdempotencyKey(), request.getRetryCount() > 0);
        } catch (RuntimeException e) {
            result = null;
        }
        String payoutId = result;
        tx.executeWithoutResult(status -> {
            Settlement s = settlements.findLockedBySettlementId(id).orElseThrow();
            if (!"PROCESSING".equals(s.getStatus()) || !request.getRetryCount().equals(s.getRetryCount())) return;
            LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);
            s.setUpdatedAt(now);
            if (payoutId == null || payoutId.isBlank()) {
                s.setFailureCode("RESULT_UNKNOWN");
                s.setNextRetryAt(now.plusMinutes(2));
                return;
            }
            s.setStatus("PAID");
            s.setPaidAt(now);
            s.setProviderPayoutId(payoutId);
            s.setFailureCode(null);
            s.setNextRetryAt(null);
            notices.create(account.getMemberId(), "SETTLEMENT", "판매대금 지급 완료",
                    "양도 주문 " + s.getTransferOrderId() + " · " + s.getNetAmount() + "원"
                            + (payoutId.startsWith("MOCK-") ? " (모의 지급)" : ""));
        });
    }

    private Settlement claim(Long id) {
        Settlement s = settlements.findLockedBySettlementId(id).orElseThrow();
        LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);
        if (!List.of("PENDING", "PROCESSING", "FAILED").contains(s.getStatus())
                || s.getPayableAt().isAfter(now) || s.getNextRetryAt() == null || s.getNextRetryAt().isAfter(now)) return null;
        s.setUpdatedAt(now);
        if (s.getRetryCount() >= 3) {
            s.setStatus("HELD");
            s.setHoldReason("지급 결과 확인 필요");
            s.setNextRetryAt(null);
            return null;
        }
        if (!"PENDING".equals(s.getStatus())) s.setRetryCount(s.getRetryCount() + 1);
        s.setStatus("PROCESSING");
        s.setNextRetryAt(now.plusMinutes(5));
        return s;
    }

    @Transactional(readOnly = true)
    public List<SettlementDTO> list(String loginId) {
        Long memberId = members.findByLoginIdAndStatus(loginId, "ACTIVE").orElseThrow().getMemberId();
        List<Long> ids = accounts.findByMemberId(memberId).stream().map(SettlementAccount::getSettlementAccountId).toList();
        if (ids.isEmpty()) return List.of();
        return settlements.findBySettlementAccountIdInOrderBySettlementIdDesc(ids).stream().map(s -> {
            SettlementDTO dto = new SettlementDTO();
            dto.setSettlementId(s.getSettlementId().toString());
            dto.setTransferOrderId(s.getTransferOrderId().toString());
            dto.setNetAmount(s.getNetAmount());
            dto.setStatus(s.getStatus());
            dto.setPayableAt(s.getPayableAt().toInstant(ZoneOffset.UTC));
            dto.setHoldReason(s.getHoldReason());
            if (s.getPaidAt() != null) dto.setPaidAt(s.getPaidAt().toInstant(ZoneOffset.UTC));
            dto.setCreatedAt(s.getCreatedAt().toInstant(ZoneOffset.UTC));
            dto.setUpdatedAt(s.getUpdatedAt().toInstant(ZoneOffset.UTC));
            return dto;
        }).toList();
    }
}
