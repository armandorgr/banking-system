package com.banking.system.account.service.application.service.port.input.service;

import com.banking.system.account.service.application.service.dto.response.AccountResponse;

import java.util.UUID;

public interface AccountQueryService {

    AccountResponse getAccountById(UUID accountId);

    AccountResponse getAccountByUserId(UUID userId);
}
