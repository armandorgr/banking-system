package com.banking.system.account.service.application.service.dto.message;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BalanceConfirmationRequest {
    private String sagaId;
    private String transferId;
    private String accountId;
    private String reservationId;
    private Instant createdAt;
}
