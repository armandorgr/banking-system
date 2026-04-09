package com.banking.system.account.service.application.service.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
@Builder
public class AccountResponse {

    private final UUID accountId;
    private final UUID userId;
    private final BigDecimal balance;
    private final String status;
}
