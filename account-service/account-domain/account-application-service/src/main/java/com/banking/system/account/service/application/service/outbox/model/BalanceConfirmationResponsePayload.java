package com.banking.system.account.service.application.service.outbox.model;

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
public class BalanceConfirmationResponsePayload {
    @JsonProperty("transferId")
    private String transferId;
    @JsonProperty("accountId")
    private String accountId;
    @JsonProperty("reservationId")
    private String reservationId;
    @JsonProperty("status")
    private String status;          // SUCCESS | FAILED
    @JsonProperty("reason")
    private String reason;          // null on success
    @JsonProperty("createdAt")
    private ZonedDateTime createdAt;
}
