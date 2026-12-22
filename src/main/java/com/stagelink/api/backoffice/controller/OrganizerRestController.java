package com.stagelink.api.backoffice.controller;

import com.stagelink.api.backoffice.service.BackofficeService;
import com.stagelink.api.member.dto.OrganizerDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.security.Principal;
import com.stagelink.api.performance.service.DiscountService;
import java.util.List;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequiredArgsConstructor
public class OrganizerRestController {

    private final BackofficeService service;

    @GetMapping("/api/organizer/dashboard")
    public BackofficeService.Summary organizer(Principal principal) {
        return service.dashboard(principal.getName(), false);
    }

    @PutMapping("/api/organizer/me")
    public OrganizerDTO updateContact(Principal principal, @jakarta.validation.Valid @RequestBody BackofficeService.Contact contact) {
        return service.updateContact(principal.getName(), contact);
    }

    @GetMapping("/api/organizer/me")
    public OrganizerDTO profile(Principal principal) {
        return service.selectOrganizer(principal.getName());
    }

    @PostMapping({"/api/organizer/shows", "/api/organizer/shows/{id}"})
    public String submit(Principal principal, @PathVariable(required = false) Long id,
                         @RequestPart("data") BackofficeService.Submission dto,
                         @RequestPart(value = "file", required = false) MultipartFile file) {
        return service.submit(principal.getName(), id, dto, file);
    }

    @GetMapping("/api/organizer/venues/{id}/sections")
    public java.util.Map<String, Long> sections(Principal principal, @PathVariable Long id) {
        return service.organizerSections(principal.getName(), id);
    }

    @GetMapping("/api/organizer/shows/{id}/proposal")
    public List<BackofficeService.Sale> proposal(Principal principal, @PathVariable Long id) {
        return service.proposedSales(principal.getName(), id, false);
    }

    @GetMapping("/api/organizer/shows/{id}/discounts")
    public List<DiscountService.Selection> discounts(Principal principal, @PathVariable Long id) {
        return service.discountList(principal.getName(), id, false);
    }

    @PutMapping("/api/organizer/shows/{id}/discounts")
    public void updateDiscounts(Principal principal, @PathVariable Long id,
                                @RequestBody List<DiscountService.Selection> choices) {
        service.updateDiscounts(principal.getName(), id, choices);
    }
}
