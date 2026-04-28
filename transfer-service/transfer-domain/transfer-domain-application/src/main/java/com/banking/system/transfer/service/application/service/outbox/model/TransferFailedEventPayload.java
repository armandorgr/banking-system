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
public class TransferFailedEventPayload {
    @JsonProperty("transferId")
    private String transferId;
    @JsonProperty("reason")
    private String reason;
    @JsonProperty("createdAt")
    private ZonedDateTime createdAt;
}
