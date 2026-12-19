package com.stagelink.api.payment.service;

import com.stagelink.api.member.entity.Member;
import com.stagelink.api.member.repository.MemberRepository;
import com.stagelink.api.payment.dto.SettlementAccountDTO;
import com.stagelink.api.payment.entity.SettlementAccount;
import com.stagelink.api.payment.repository.SettlementAccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class SettlementAccountService {

    private final SettlementAccountRepository accounts;
    private final MemberRepository members;
    private final PlatformTransactionManager transactionManager;
    private final Optional<PayoutGateway> gateway;

    private Member active(Member member) {
        if (!"ACTIVE".equals(member.getStatus())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "회원 상태를 확인해 주세요.");
        }
        return member;
    }

    // 응답에는 지급 참조값을 포함하지 않는다.
    public record AccountView(String bankCode, String holder, String lastFour, boolean verified, String mode) {}

    private String mode() {
        return gateway.map(g -> g.isSimulation() ? "TEST" : "LIVE").orElse("UNAVAILABLE");
    }

    public AccountView current(String loginId) {
        Member member = active(members.findByLoginId(loginId).orElseThrow());
        return accounts.findByMemberIdAndStatus(member.getMemberId(), "VERIFIED")
                .map(this::view).orElse(new AccountView(null, member.getMemberName(), null, false, mode()));
    }

    private AccountView view(SettlementAccount account) {
        String ref = account.getAccountNumber();
        return new AccountView(account.getBankCode(), account.getAccountHolder(),
                ref.startsWith("MOCK-") ? ref.substring(Math.max(0, ref.length() - 4)) : null, true, mode());
    }

    public AccountView register(String loginId, SettlementAccountDTO request, boolean preview) {
        Member owner = active(members.findByLoginId(loginId).orElseThrow());
        checkName(owner, request);
        // 외부 확인을 기다리는 동안 회원 잠금을 유지하지 않는다.
        String reference = gateway.orElseThrow(() -> new ResponseStatusException(
                HttpStatus.SERVICE_UNAVAILABLE, "계좌 인증 서비스가 준비되지 않았습니다."))
                .verify(request.getBankCode(), request.getAccountNumber(), owner.getMemberName());
        if (preview) {
            return new AccountView(request.getBankCode(), owner.getMemberName(), request.getAccountNumber().substring(request.getAccountNumber().length() - 4), true, mode());
        }

        return new TransactionTemplate(transactionManager).execute(status -> {
            Member member = active(members.findMemberByLoginId(loginId).orElseThrow());
            checkName(member, request);
            // 이전 정산의 지급 대상은 보존하고 이후 거래부터 신규 계좌를 사용한다.
            LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);
            accounts.findByMemberIdAndStatus(member.getMemberId(), "VERIFIED").ifPresent(old -> {
                old.setStatus("INACTIVE");
                old.setUpdatedAt(now);
                accounts.flush();
            });
            SettlementAccount account = new SettlementAccount();
            account.setMemberId(member.getMemberId());
            account.setBankCode(request.getBankCode());
            account.setAccountNumber(reference);
            account.setAccountHolder(member.getMemberName());
            account.setStatus("VERIFIED");
            account.setVerifiedAt(now);
            account.setCreatedAt(now);
            account.setUpdatedAt(now);
            return view(accounts.save(account));
        });
    }

    private void checkName(Member member, SettlementAccountDTO request) {
        if (!member.getMemberName().equals(request.getAccountHolder().trim())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "회원 본인 명의만 등록할 수 있습니다.");
        }
    }

    public SettlementAccount requireVerified(Long memberId) {
        return accounts.findByMemberIdAndStatus(memberId, "VERIFIED")
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.CONFLICT, "정산 계좌를 먼저 등록해 주세요."));
    }
}
