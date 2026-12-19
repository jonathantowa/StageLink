package com.stagelink.api.operations.controller;

import com.stagelink.api.operations.service.OperationsService;
import com.stagelink.api.member.dto.MemberRestrictionDTO;
import com.stagelink.api.member.dto.OrganizerDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.security.Principal;
import java.util.List;

@RestController
@RequiredArgsConstructor
public class OperationsRestController {

    private final OperationsService service;

    @GetMapping("/api/admin/dashboard")
    public OperationsService.Summary admin(Principal principal) {
        return service.dashboard(principal.getName(), true);
    }

    @GetMapping("/api/organizer/dashboard")
    public OperationsService.Summary organizer(Principal principal) {
        return service.dashboard(principal.getName(), false);
    }

    @GetMapping("/api/organizer/me")
    public OrganizerDTO profile(Principal principal) {
        return service.selectOrganizer(principal.getName());
    }

    @GetMapping("/api/admin/members/{id}/restrictions")
    public List<MemberRestrictionDTO> restrictions(@PathVariable Long id) {
        return service.restrictionHistory(id);
    }

    @PostMapping({"/api/organizer/shows", "/api/organizer/shows/{id}"})
    public String submit(Principal principal, @PathVariable(required = false) Long id,
                         @RequestBody OperationsService.Submission dto) {
        return service.submit(principal.getName(), id, dto);
    }

    @GetMapping("/api/admin/shows/{id}/sections")
    public java.util.Map<String, Long> sections(Principal principal, @PathVariable Long id) {
        return service.sections(principal.getName(), id);
    }

    @PostMapping("/api/admin/shows/{id}/sessions")
    public String open(Principal principal, @PathVariable Long id, @RequestBody OperationsService.Sale sale) {
        return service.open(principal.getName(), id, sale);
    }

    public record Decision(String status, String reason) {}

    @PostMapping("/api/admin/shows/{id}/decision")
    public void review(Principal principal, @PathVariable Long id, @RequestBody Decision dto) {
        service.review(principal.getName(), id, dto.status(), dto.reason());
    }
}
