package com.stagelink.api.payment.dto;

import lombok.Getter;
import lombok.Setter;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

@Getter
@Setter
public class SettlementAccountDTO {

    @NotBlank
    @Pattern(regexp = "004|088|020|081|090|092")
    private String bankCode;

    @NotBlank
    @Pattern(regexp = "[0-9]{8,16}")
    private String accountNumber;

    @NotBlank
    private String accountHolder;
}
