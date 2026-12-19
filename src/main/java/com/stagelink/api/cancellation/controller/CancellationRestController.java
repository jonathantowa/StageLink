package com.stagelink.api.cancellation.controller;

import com.stagelink.api.cancellation.dto.*;
import com.stagelink.api.cancellation.service.CancellationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.security.Principal;
import java.util.List;

@RestController
@RequiredArgsConstructor
public class CancellationRestController {

    private final CancellationService service;

    @PostMapping("/api/reservations/{id}/cancellations/preview")
    public List<CancellationService.Quote> preview(@PathVariable Long id, @RequestBody List<String> selected, Principal principal) {
        return service.previewCancellation(principal.getName(), id, selected);
    }

    @PostMapping("/api/reservations/{id}/cancellations")
    @ResponseStatus(org.springframework.http.HttpStatus.CREATED)
    public CancellationDTO cancel(@PathVariable Long id, @Valid @RequestBody CancellationRequestDTO dto, Principal principal) {
        return service.requestCancellation(principal.getName(), id, dto);
    }

    @GetMapping("/api/cancellations")
    public List<CancellationDTO> mine(Principal principal) {
        return service.myCancellations(principal.getName());
    }

    @GetMapping("/api/reservations/{id}/cancellations")
    public List<CancellationDTO> history(@PathVariable Long id, Principal principal) {
        return service.selectCancellations(principal.getName(), id);
    }

    @GetMapping("/api/cancellations/{id}/items")
    public List<CancellationItemDTO> items(@PathVariable Long id, Principal principal) {
        return service.selectCancellationItems(principal.getName(), id);
    }

    @GetMapping("/api/cancellations/{id}/refunds")
    public List<RefundDTO> refunds(@PathVariable Long id, Principal principal) {
        return service.selectRefunds(principal.getName(), id);
    }

    public record SessionNotice(String reason, String detail) {}

    @PostMapping("/api/admin/sessions/{id}/cancel")
    public int cancelSession(@PathVariable Long id, @RequestBody SessionNotice notice, Principal principal) {
        return service.cancelSession(principal.getName(), id, notice.reason(), notice.detail());
    }
}
