package com.stagelink.api.payment.controller;

import com.stagelink.api.payment.dto.SettlementAccountDTO;
import com.stagelink.api.payment.dto.SettlementDTO;
import com.stagelink.api.payment.service.SettlementAccountService;
import com.stagelink.api.payment.service.SettlementService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/settlements")
@RequiredArgsConstructor
public class SettlementAccountRestController {

    private final SettlementAccountService accounts;
    private final SettlementService settlements;

    @GetMapping("/account")
    public SettlementAccountService.AccountView current(Principal principal) {
        return accounts.current(principal.getName());
    }

    @PostMapping("/account")
    public SettlementAccountService.AccountView register(Principal principal,
            @Valid @RequestBody SettlementAccountDTO request,
            @RequestParam(defaultValue = "false") boolean preview) {
        return accounts.register(principal.getName(), request, preview);
    }

    @GetMapping
    public List<SettlementDTO> list(Principal principal) {
        return settlements.list(principal.getName());
    }
}
