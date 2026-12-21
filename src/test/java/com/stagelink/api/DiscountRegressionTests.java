package com.stagelink.api;

import com.stagelink.api.performance.repository.DiscountRuleRepository;
import com.stagelink.api.performance.service.DiscountService;
import com.stagelink.api.reservation.repository.ReservationItemRepository;
import com.stagelink.api.reservation.repository.ReservationRepository;
import com.stagelink.api.transfer.service.TransferService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@Transactional
class DiscountRegressionTests extends H2IntegrationTest {

    @Autowired DiscountService discounts;
    @Autowired DiscountRuleRepository rules;
    @Autowired ReservationRepository reservations;
    @Autowired ReservationItemRepository items;
    @Autowired TransferService transfers;

    private String studentRule() {
        var now = Instant.now();
        discounts.replace(1L, List.of(new DiscountService.Selection("STUDENT", null,
                now.minusSeconds(60), now.plusSeconds(3600))));
        return rules.findByPerformanceIdAndStatusOrderByDiscountIdAsc(1L, "ACTIVE")
                .getFirst().getDiscountId().toString();
    }

    @Test
    void proofDiscountStaysNonTransferableAfterRetirement() {
        var order = reservations.findById(1L).orElseThrow();
        var seats = items.findByReservationIdOrderBySessionSeatIdAsc(1L);
        discounts.apply(order, seats, Map.of("1", studentRule()));
        assertEquals(24000L, seats.getFirst().getDiscountAmount());
        assertEquals(0L, seats.getLast().getDiscountAmount());
        discounts.replace(1L, List.of());
        assertTrue(discounts.requiresProof(seats.getFirst()));
        assertTrue(transfers.preview("bob", 1L).getUnavailableReason().contains("증빙"));
    }

    @Test
    void rejectsTwoStudentSeats() {
        var order = reservations.findById(1L).orElseThrow();
        var seats = items.findByReservationIdOrderBySessionSeatIdAsc(1L);
        var rule = studentRule();
        var error = assertThrows(ResponseStatusException.class,
                () -> discounts.apply(order, seats, Map.of("1", rule, "2", rule)));
        assertEquals(400, error.getStatusCode().value());
    }
}
