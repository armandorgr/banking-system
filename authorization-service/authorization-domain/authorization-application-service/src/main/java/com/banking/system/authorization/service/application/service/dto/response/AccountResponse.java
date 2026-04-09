package com.banking.system.authorization.service.application.service.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.Instant;

@Getter
@Builder
@AllArgsConstructor
public class AccountResponse {
    private String sagaId;
    private String userId;
    private String accountId;
    private Instant createdAt;
}
