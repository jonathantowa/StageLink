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

    @GetMapping("/api/admin/members")
    public List<BackofficeService.AccountRow> accounts(Principal principal) {
        return service.accounts(principal.getName());
    }

    @PostMapping("/api/admin/members/restrictions")
    public void restrict(Principal principal, @RequestBody BackofficeService.RestrictionChange request) {
        service.changeRestriction(principal.getName(), request);
    }

    @GetMapping("/api/admin/members/restrictions")
    public List<MemberRestrictionDTO> history(Principal principal, @org.springframework.web.bind.annotation.RequestParam String account) {
        return service.accountHistory(principal.getName(), account);
    }

    @GetMapping("/api/admin/members/{id}/restrictions")
    public List<MemberRestrictionDTO> restrictions(Principal principal, @PathVariable Long id) {
        return service.restrictionHistory(principal.getName(), id);
    }

    @GetMapping("/api/admin/shows/{id}/proposal")
    public List<BackofficeService.Sale> proposal(Principal principal, @PathVariable Long id) {
        return service.proposedSales(principal.getName(), id, true);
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
