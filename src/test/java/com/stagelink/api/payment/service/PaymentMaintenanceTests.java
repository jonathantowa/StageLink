package com.stagelink.api.payment.service;

import org.junit.jupiter.api.Test;

import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.*;

class PaymentMaintenanceTests {

    @Test
    void maintenanceAcrossMidnight() {
        LocalTime start = LocalTime.of(23, 30);
        LocalTime end = LocalTime.of(0, 30);
        assertFalse(PaymentService.isMaintenanceTime(start.minusSeconds(1), start, end));
        assertTrue(PaymentService.isMaintenanceTime(start, start, end));
        assertTrue(PaymentService.isMaintenanceTime(LocalTime.MIDNIGHT, start, end));
        assertTrue(PaymentService.isMaintenanceTime(end.minusSeconds(1), start, end));
        assertFalse(PaymentService.isMaintenanceTime(end, start, end));
    }
}
