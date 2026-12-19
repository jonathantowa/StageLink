package com.stagelink.api.member.service;

import java.util.List;
import com.stagelink.api.reservation.repository.ReservationRepository;
import com.stagelink.api.payment.repository.PaymentRepository;
import com.stagelink.api.payment.repository.SettlementRepository;
import com.stagelink.api.cancellation.repository.RefundRepository;
import com.stagelink.api.cancellation.repository.CancellationRepository;
import com.stagelink.api.transfer.repository.TransferOrderRepository;
import com.stagelink.api.transfer.repository.TransferListingRepository;
import com.stagelink.api.payment.repository.SettlementAccountRepository;
import com.stagelink.api.community.repository.DisputeRepository;
import com.stagelink.api.ticket.repository.TicketRepository;
import com.stagelink.api.reservation.repository.ReservationItemRepository;
import com.stagelink.api.performance.repository.PerformanceSessionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

// 진행 중인 거래를 정리하기 전에 회원 상태가 변경되는 것을 막는다.
// MemberService의 회원 잠금과 같은 트랜잭션에서 호출한다.
@Service
@RequiredArgsConstructor
public class WithdrawalService {

    private final ReservationRepository reservationRepository;
    private final PaymentRepository paymentRepository;
    private final SettlementRepository settlementRepository;
    private final RefundRepository refundRepository;
    private final CancellationRepository cancellationRepository;
    private final TransferOrderRepository transferOrderRepository;
    private final TransferListingRepository transferListingRepository;
    private final SettlementAccountRepository settlementAccountRepository;
    private final DisputeRepository disputeRepository;
    private final TicketRepository ticketRepository;
    private final ReservationItemRepository reservationItemRepository;
    private final PerformanceSessionRepository performanceSessionRepository;

    public void validateWithdrawal(Long id) {
        String reason = withdrawalBlock(id);
        if (reason != null) throw new ResponseStatusException(HttpStatus.CONFLICT, reason);
    }

    // 탈퇴 화면의 사전 안내와 최종 탈퇴 시점에 같은 제한 조건을 확인한다.
    public String withdrawalBlock(Long id) {
        if (reservationRepository.existsByMemberIdAndStatus(id, "PENDING")
                || paymentRepository.existsByPayerMemberIdAndStatus(id, "PENDING"))
            return "결제 대기 중인 예매나 결제가 있습니다.";

        var listings = transferListingRepository.findBySellerId(id);
        if (listings.stream().anyMatch(l -> List.of("OPEN", "LOCKED").contains(l.getStatus()))
                || transferOrderRepository.existsByBuyerIdAndStatusIn(id, List.of("PENDING_ACCEPTANCE", "PENDING_PAYMENT", "PAID")))
            return "진행 중인 양도 거래가 있습니다.";

        var accounts = settlementAccountRepository.findByMemberId(id).stream().map(a -> a.getSettlementAccountId()).toList();
        if (!accounts.isEmpty() && settlementRepository.existsBySettlementAccountIdInAndStatusIn(
                accounts, List.of("PENDING", "PROCESSING", "HELD", "FAILED")))
            return "정산이 끝나지 않은 거래가 있습니다.";

        var payments = paymentRepository.findByPayerMemberId(id).stream().map(p -> p.getPaymentId()).toList();
        if (cancellationRepository.existsByRequestedByAndStatus(id, "REQUESTED")
                || (!payments.isEmpty() && refundRepository.existsByPaymentIdInAndStatusIn(payments, List.of("REQUESTED", "PROCESSING", "FAILED"))))
            return "취소 또는 환불 처리를 확인해 주세요.";

        // 분쟁을 신청한 회원뿐 아니라 거래 상대방도 확인한다.
        var open = List.of("OPEN", "REVIEWING");
        var orders = new java.util.ArrayList<>(transferOrderRepository.findByBuyerIdOrderByCreatedAtDescTransferOrderIdDesc(id));
        if (!listings.isEmpty()) orders.addAll(transferOrderRepository.findByListingIdIn(
                listings.stream().map(l -> l.getListingId()).toList()));
        if (disputeRepository.existsByReporterIdAndStatusIn(id, open)
                || (!orders.isEmpty() && disputeRepository.existsByTransferOrderIdInAndStatusIn(
                orders.stream().map(o -> o.getTransferOrderId()).toList(), open)))
            return "처리 중인 분쟁이 있습니다.";

        // 양도받은 티켓은 예매자 대신 현재 소유자를 기준으로 확인한다.
        LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);
        for (var ticket : ticketRepository.findByOwnerMemberIdOrderByIssuedAtDescTicketIdDesc(id)) {
            if (!List.of("ACTIVE", "LOCKED").contains(ticket.getStatus())) continue;
            var item = reservationItemRepository.findById(ticket.getReservationItemId()).orElseThrow();
            var reservation = reservationRepository.findById(item.getReservationId()).orElseThrow();
            var session = performanceSessionRepository.findById(reservation.getSessionId()).orElseThrow();
            if ("LOCKED".equals(ticket.getStatus()) || session.getEndsAt().isAfter(now))
                return "보유 중인 티켓이 있습니다.";
        }
        return null;
    }
}
