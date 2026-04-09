package com.banking.system.account.service.application.service.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReserveBalanceCommand {

    @NotNull
    private UUID accountId;

    @NotNull
    private BigDecimal amount;

    @NotNull
    private UUID transferId;
}
