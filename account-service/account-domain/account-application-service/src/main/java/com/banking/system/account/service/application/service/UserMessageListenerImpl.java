package com.banking.system.account.service.application.service;

import com.banking.system.account.service.application.service.dto.message.accountRequest;
import com.banking.system.account.service.application.service.helper.AccountOutboxHelper;
import com.banking.system.account.service.application.service.mapper.AccountDomainMapper;
import com.banking.system.account.service.application.service.outbox.model.AccountCreatedEventPayload;
import com.banking.system.account.service.application.service.port.input.message.listener.UserMessageListener;
import com.banking.system.account.service.application.service.port.output.repository.AccountRepository;
import com.banking.system.account.service.domain.entity.Account;
import com.banking.system.account.service.domain.event.AccountCreatedEvent;
import com.banking.system.account.service.domain.service.AccountDomainService;
import com.banking.system.outbox.model.OutboxStatus;
import com.banking.system.saga.SagaStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserMessageListenerImpl implements UserMessageListener {

    private final AccountDomainService accountDomainService;
    private final AccountDomainMapper accountDomainMapper;
    private final AccountOutboxHelper accountOutboxHelper;
    private final AccountRepository accountRepository;

    @Override
    @Transactional
    public void userCreated(accountRequest accountRequest) {
        log.info("Creating account for user: {}", accountRequest.getId());

        Account account = accountDomainMapper.userModelToUser(accountRequest);
        AccountCreatedEvent event = accountDomainService.validateAndInitiateAccountCreation(account);

        Account savedAccount = accountRepository.save(event.getAccount());
        log.info("Account created with id: {}", savedAccount.getId().getValue());

        AccountCreatedEventPayload payload = accountDomainMapper.accountCreatedEventToPayload(event);
        accountOutboxHelper.saveAccountCreatedOutboxMessage(event, payload, UUID.fromString(accountRequest.getSagaId()), SagaStatus.STARTED, OutboxStatus.STARTED);
    }
}
