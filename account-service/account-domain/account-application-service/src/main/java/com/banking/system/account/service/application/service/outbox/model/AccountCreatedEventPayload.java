package com.banking.system.account.service.application.service.outbox.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AccountCreatedEventPayload {

    private String accountId;
    private String userId;
    private BigDecimal balance;
    private String status;
    private ZonedDateTime createdAt;
}
