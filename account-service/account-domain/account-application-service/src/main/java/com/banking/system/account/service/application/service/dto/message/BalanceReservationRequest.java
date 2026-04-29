package com.banking.system.account.service.application.service.dto.message;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BalanceReservationRequest {
    private String sagaId;
    private String transferId;
    private String fromAccountId;
    private String toAccountId;
    private BigDecimal amount;
    private Instant createdAt;
}
