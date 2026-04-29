package com.banking.system.transfer.service.application.service.outbox.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.ZonedDateTime;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BalanceConfirmationRequestPayload {
    @JsonProperty("transferId")
    private String transferId;
    @JsonProperty("accountId")
    private String accountId;
    @JsonProperty("reservationId")
    private String reservationId;
    @JsonProperty("createdAt")
    private ZonedDateTime createdAt;
}
