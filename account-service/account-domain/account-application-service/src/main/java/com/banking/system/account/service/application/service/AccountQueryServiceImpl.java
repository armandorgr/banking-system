package com.banking.system.account.service.application.service;

import com.banking.system.account.service.application.service.dto.response.AccountResponse;
import com.banking.system.account.service.application.service.mapper.AccountDomainMapper;
import com.banking.system.account.service.application.service.port.input.service.AccountQueryService;
import com.banking.system.account.service.application.service.port.output.repository.AccountRepository;
import com.banking.system.account.service.domain.entity.Account;
import com.banking.system.account.service.domain.exception.AccountNotFoundException;
import com.banking.system.account.service.domain.valueobject.AccountId;
import com.banking.system.common.domain.valueobject.UserId;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class AccountQueryServiceImpl implements AccountQueryService {

    private final AccountRepository accountRepository;
    private final AccountDomainMapper accountDomainMapper;

    @Override
    public AccountResponse getAccountById(UUID accountId) {
        log.info("Fetching account by id: {}", accountId);

        Account account = accountRepository.findById(AccountId.of(accountId))
                .orElseThrow(() -> new AccountNotFoundException(
                        "Account not found with id: " + accountId));

        return accountDomainMapper.accountToAccountResponse(account);
    }

    @Override
    public AccountResponse getAccountByUserId(UUID userId) {
        log.info("Fetching account by userId: {}", userId);

        Account account = accountRepository.findByUserId(UserId.of(userId))
                .orElseThrow(() -> new AccountNotFoundException(
                        "Account not found for userId: " + userId));

        return accountDomainMapper.accountToAccountResponse(account);
    }
}
