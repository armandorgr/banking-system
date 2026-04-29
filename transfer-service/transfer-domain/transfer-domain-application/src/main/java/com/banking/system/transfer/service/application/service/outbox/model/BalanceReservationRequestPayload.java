package com.banking.system.transfer.service.application.service.outbox.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.ZonedDateTime;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BalanceReservationRequestPayload {
    @JsonProperty("transferId")
    private String transferId;
    @JsonProperty("fromAccountId")
    private String fromAccountId;
    @JsonProperty("toAccountId")
    private String toAccountId;
    @JsonProperty("amount")
    private BigDecimal amount;
    @JsonProperty("createdAt")
    private ZonedDateTime createdAt;
}
