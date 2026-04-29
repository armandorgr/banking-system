package com.banking.system.transfer.service.application.service.dto.message;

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
public class BalanceReservationResponse {
    private String sagaId;
    private String transferId;
    private String reservationId;
    private String accountId;
    private BigDecimal amount;
    private BalanceReservationStatus status;
    private String reason;
    private Instant createdAt;
}
