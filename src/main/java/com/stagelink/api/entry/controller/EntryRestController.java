package com.stagelink.api.entry.controller;

import com.stagelink.api.entry.dto.EntryDTO;
import com.stagelink.api.entry.service.EntryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.security.Principal;
import org.springframework.http.ProblemDetail;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequiredArgsConstructor
public class EntryRestController {

    private final EntryService entryService;

    // 현장에는 입장 거절 사유만 전달하고 QR 원문은 반환하지 않는다.
    @ExceptionHandler(ResponseStatusException.class)
    public ProblemDetail entryError(ResponseStatusException error) {
        return ProblemDetail.forStatusAndDetail(error.getStatusCode(), error.getReason());
    }

    @PostMapping("/api/entry-validations")
    public EntryDTO admit(@Valid @RequestBody EntryDTO.Request request, Principal principal) {
        return entryService.admit(principal.getName(), request);
    }
}
