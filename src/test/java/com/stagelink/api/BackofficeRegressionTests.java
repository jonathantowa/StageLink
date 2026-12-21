package com.stagelink.api;

import com.stagelink.api.backoffice.service.BackofficeService;
import com.stagelink.api.entry.dto.EntryDTO;
import com.stagelink.api.entry.service.EntryService;
import com.stagelink.api.ticket.service.TicketAccessCodeService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Transactional
class BackofficeRegressionTests extends H2IntegrationTest {

    @Autowired private WebApplicationContext context;
    @Autowired private BackofficeService backoffice;
    @Autowired private TicketAccessCodeService codes;
    @Autowired private EntryService entry;

    @Test
    void dashboardAndRestrictionPermissions() throws Exception {
        var mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
        var admin = user("admin").roles("ADMIN");
        var organizer = user("organizer").roles("ORGANIZER");
        var member = user("alice").roles("USER");
        mvc.perform(get("/api/admin/dashboard").with(admin)).andExpect(status().isOk());
        mvc.perform(get("/api/organizer/dashboard").with(organizer)).andExpect(status().isOk());
        mvc.perform(get("/api/admin/dashboard").with(organizer)).andExpect(status().isForbidden());
        mvc.perform(get("/api/organizer/dashboard").with(admin)).andExpect(status().isForbidden());
        mvc.perform(get("/api/admin/dashboard").with(member)).andExpect(status().isForbidden());
        mvc.perform(get("/api/organizer/dashboard").with(member)).andExpect(status().isForbidden());
        mvc.perform(get("/api/admin/members/3/restrictions").with(admin)).andExpect(status().isOk());
        mvc.perform(get("/api/admin/members/3/restrictions").with(organizer)).andExpect(status().isForbidden());
    }

    @Test
    void organizerDashboardOnlyContainsOwnShowsAndSessions() {
        var first = backoffice.dashboard("organizer", false);
        var second = backoffice.dashboard("organizer2", false);
        assertTrue(first.shows().stream().anyMatch(s -> "9103".equals(s.id())));
        assertTrue(second.shows().stream().anyMatch(s -> "9105".equals(s.id())));
        assertTrue(first.sessions().stream().anyMatch(s -> "9103".equals(s.id())));
        assertTrue(second.sessions().stream().anyMatch(s -> "9105".equals(s.id())));
        assertTrue(first.shows().stream().noneMatch(s -> "9105".equals(s.id())));
        assertTrue(second.shows().stream().noneMatch(s -> "9103".equals(s.id())));
        assertTrue(first.sessions().stream().noneMatch(s -> "9105".equals(s.showId())));
        assertTrue(second.sessions().stream().noneMatch(s -> "9103".equals(s.showId())));
    }

    @Test
    void restrictionHistoryRequiresAdmin() {
        var error = assertThrows(ResponseStatusException.class,
                () -> backoffice.restrictionHistory("organizer", 3L));
        assertEquals(HttpStatus.FORBIDDEN, error.getStatusCode());
    }

    @Test
    void onlyAssignedOrganizerCanAdmitTicket() {
        // 초기화 직후 입장 가능한 회차에서 같은 QR로 주최사만 바꿔 비교한다.
        var request = new EntryDTO.Request();
        request.setSessionId("9103");
        request.setToken(codes.selectAccessCode(9103L, () -> "alice").getQrToken());
        var error = assertThrows(ResponseStatusException.class, () -> entry.admit("organizer2", request));
        assertEquals(HttpStatus.CONFLICT, error.getStatusCode());
        assertEquals("ACCEPTED", entry.admit("organizer", request).getResult());
    }

    @Test
    void correctRejectedRequest() {
        backoffice.review("admin", 9101L, "REJECTED", "공연 소개 보완", "PENDING");
        backoffice.review("admin", 9101L, "PUBLISHED", null, "REJECTED");
        var show = backoffice.dashboard("admin", true).shows().stream()
                .filter(s -> "9101".equals(s.id())).findFirst().orElseThrow();
        assertEquals("PUBLISHED", show.status());
        assertNull(show.reason());
    }

    @Test
    void staleCorrectionCannotApprovePendingRequest() {
        var error = assertThrows(ResponseStatusException.class,
                () -> backoffice.review("admin", 9101L, "PUBLISHED", null, "REJECTED"));
        assertEquals(HttpStatus.CONFLICT, error.getStatusCode());
    }
}
