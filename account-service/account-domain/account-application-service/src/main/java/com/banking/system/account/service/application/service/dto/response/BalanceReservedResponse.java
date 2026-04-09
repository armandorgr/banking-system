package com.banking.system.account.service.application.service.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
@Builder
public class BalanceReservedResponse {

    private final UUID reservationId;
    private final UUID accountId;
    private final BigDecimal amount;
    private final UUID transferId;
}
