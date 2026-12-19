package com.stagelink.api;

import com.stagelink.api.notification.service.NotificationService;
import com.stagelink.api.performance.repository.PerformanceSessionRepository;
import com.stagelink.api.ticket.repository.TicketRepository;
import com.stagelink.api.ticket.service.TicketAccessCodeService;
import com.stagelink.api.transfer.dto.TransferDecisionRequestDTO;
import com.stagelink.api.transfer.dto.TransferListingRequestDTO;
import com.stagelink.api.transfer.dto.TransferPurchaseRequestDTO;
import com.stagelink.api.transfer.repository.TransferStatusHistoryRepository;
import com.stagelink.api.transfer.service.TransferService;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

// 통합 테스트 서버와 분리된 H2에서 각 검증이 끝나면 변경을 롤백한다.
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:transfer_regression;MODE=Oracle;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE",
        "transfer.mail.enabled=false"
})
@ActiveProfiles("h2")
@Transactional
class TransferRegressionTests {

    @Autowired private TransferService transfers;
    @Autowired private TicketAccessCodeService codes;
    @Autowired private TicketRepository tickets;
    @Autowired private NotificationService notifications;
    @Autowired private TransferStatusHistoryRepository histories;
    @Autowired private PerformanceSessionRepository sessions;
    @Autowired private EntityManager entityManager;

    private TransferPurchaseRequestDTO purchaseRequest() {
        var request = new TransferPurchaseRequestDTO();
        request.setListingId("2");
        request.setIdempotencyKey("public-purchase-repeat");
        request.setAgreed(true);
        request.setAgreedItems(Set.of("TERMS", "RIGHTS", "REFUND", "SCHEDULE"));
        request.setTermsVersion(TransferService.TERMS_VERSION);
        return request;
    }

    @Test
    void repeatedPurchaseReturnsSameOrder() {
        var request = purchaseRequest();
        var first = transfers.purchase("bob", request);
        entityManager.flush();
        assertEquals("PENDING_PAYMENT", first.getStatus());
        assertEquals(first.getTransferOrderId(), transfers.purchase("bob", request).getTransferOrderId());
        request.setListingId("3");
        var failure = assertThrows(ResponseStatusException.class, () -> transfers.purchase("bob", request));
        assertEquals("이미 사용된 구매 요청 식별자입니다.", failure.getReason());
    }

    @Test
    void purchaseAfterSessionCutoff() {
        // 기존 매물의 마감은 남아 있어도 앞당긴 회차의 양도 마감이 우선한다.
        var session = sessions.findById(1L).orElseThrow();
        LocalDateTime start = LocalDateTime.now(ZoneOffset.UTC).plusMinutes(30);
        session.setBookingClosesAt(start.minusHours(1));
        session.setCancelClosesAt(start.minusDays(1));
        session.setStartsAt(start);
        session.setEndsAt(start.plusHours(2));
        entityManager.flush();
        var failure = assertThrows(ResponseStatusException.class,
                () -> transfers.purchase("bob", purchaseRequest()));
        assertEquals(409, failure.getStatusCode().value());
        assertEquals("양도할 수 없는 공연 회차입니다.", failure.getReason());
    }

    @Test
    void designatedInvitationAndDecline() {
        var decline = new TransferDecisionRequestDTO();
        decline.setDecision("DECLINE");
        transfers.decide("alice", 2L, decline);
        entityManager.flush();

        var request = new TransferListingRequestDTO();
        request.setTicketId("3");
        request.setMatchingType("DESIGNATED");
        request.setDesignatedLoginId("alice");
        request.setAskingPrice(transfers.preview("carol", 3L).getAcquisitionAmount());
        request.setExpiresAt(Instant.now().plusSeconds(3600));
        request.setAgreed(true);
        request.setAgreedItems(Set.of("TERMS", "RIGHTS", "REFUND", "SCHEDULE"));
        request.setTermsVersion(TransferService.TERMS_VERSION);
        var listing = transfers.register("carol", request);
        entityManager.flush();
        Long orderId = Long.valueOf(listing.getTransferOrderId());
        var events = histories.findByTransferOrderIdOrderByOccurredAtAscHistoryIdAsc(orderId);
        assertEquals(1, events.size());
        assertEquals("DESIGNATED_INVITATION", events.getFirst().getReasonCode());
        assertEquals("PENDING_ACCEPTANCE", events.getFirst().getToStatus());
        assertEquals(1, countMessages(3L, orderId));

        transfers.decide("alice", orderId, decline);
        entityManager.flush();
        transfers.decide("alice", orderId, decline);
        assertEquals(1, countMessages(5L, orderId));
        assertEquals("ACTIVE", tickets.findById(3L).orElseThrow().getStatus());
    }

    private long countMessages(Long memberId, Long orderId) {
        return notifications.recent(memberId).stream()
                .filter(n -> "TRANSFER".equals(n.notificationType()))
                .filter(n -> n.content().startsWith("주문 " + orderId + " ·")).count();
    }

    @Test
    void seedCodeAndReissuedCode() {
        assertEquals(2, codes.selectAccessCode(1L, () -> "bob").getCodeVersion());
        var decline = new TransferDecisionRequestDTO();
        decline.setDecision("DECLINE");
        transfers.decide("alice", 2L, decline);
        var ticket = tickets.findById(3L).orElseThrow();
        var first = codes.selectAccessCode(3L, () -> "carol");
        assertEquals(1, first.getCodeVersion());
        codes.validateAccessCode(ticket, first.getQrToken());

        ticket.setStatus("LOCKED");
        var locked = assertThrows(ResponseStatusException.class,
                () -> codes.validateAccessCode(ticket, first.getQrToken()));
        assertEquals(409, locked.getStatusCode().value());

        LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);
        Long oldId = codes.revokeForTransfer(ticket, now);
        ticket.setOwnerMemberId(4L);
        codes.reissueForTransfer(ticket, oldId, now);
        ticket.setStatus("ACTIVE");
        var second = codes.selectAccessCode(3L, () -> "bob");
        assertEquals(2, second.getCodeVersion());
        codes.validateAccessCode(ticket, second.getQrToken());
        var revoked = assertThrows(ResponseStatusException.class,
                () -> codes.validateAccessCode(ticket, first.getQrToken()));
        assertEquals(409, revoked.getStatusCode().value());
        // 만료로 거부된 경우에는 폐기 검증 성공으로 집계하지 않는다.
        assumeTrue(LocalDateTime.now(ZoneOffset.UTC).isBefore(first.getQrExpiresAt()));
    }
}
