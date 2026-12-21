package com.stagelink.api.backoffice.controller;

import com.stagelink.api.backoffice.service.BackofficeService;
import com.stagelink.api.member.dto.MemberRestrictionDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.security.Principal;
import com.stagelink.api.performance.service.DiscountService;
import java.util.List;

@RestController
@RequiredArgsConstructor
public class AdminRestController {

    private final BackofficeService service;

    @GetMapping("/api/admin/dashboard")
    public BackofficeService.Summary admin(Principal principal) {
        return service.dashboard(principal.getName(), true);
    }

    @GetMapping("/api/admin/members/{id}/restrictions")
    public List<MemberRestrictionDTO> restrictions(Principal principal, @PathVariable Long id) {
        return service.restrictionHistory(principal.getName(), id);
    }

    @GetMapping("/api/admin/shows/{id}/sections")
    public java.util.Map<String, Long> sections(Principal principal, @PathVariable Long id) {
        return service.sections(principal.getName(), id);
    }

    @PostMapping("/api/admin/shows/{id}/sessions")
    public String open(Principal principal, @PathVariable Long id, @RequestBody BackofficeService.Sale sale) {
        return service.open(principal.getName(), id, sale);
    }

    public record Decision(String status, String reason, String expectedStatus) {}

    @PostMapping("/api/admin/shows/{id}/decision")
    public void review(Principal principal, @PathVariable Long id, @RequestBody Decision dto) {
        service.review(principal.getName(), id, dto.status(), dto.reason(), dto.expectedStatus());
    }

    @GetMapping("/api/admin/shows/{id}/discounts")
    public List<DiscountService.Selection> discounts(Principal principal, @PathVariable Long id) {
        return service.discountList(principal.getName(), id, true);
    }
}
