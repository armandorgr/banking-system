package com.banking.system.transfer.service.application.service.dto.message;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BalanceConfirmationResponse {
    private String sagaId;
    private String transferId;
    private String accountId;
    private String reservationId;
    private BalanceConfirmationStatus status;
    private String reason;
    private Instant createdAt;
}
