package com.banking.system.authorization.service.application.service;

import com.banking.system.authorization.service.application.service.dto.response.AccountResponse;
import com.banking.system.authorization.service.application.service.helper.AuthorizationOutboxHelper;
import com.banking.system.authorization.service.application.service.outbox.model.AuthorizationOutboxMessage;
import com.banking.system.authorization.service.application.service.port.output.repository.UserRepository;
import com.banking.system.authorization.service.domain.entity.User;
import com.banking.system.authorization.service.domain.exception.AuthorizationDomainException;
import com.banking.system.authorization.service.domain.service.AuthorizationDomainService;
import com.banking.system.authorization.service.domain.valueobject.AccountId;
import com.banking.system.common.domain.valueobject.UserId;
import com.banking.system.saga.SagaStatus;
import com.banking.system.saga.SagaStep;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Component
public class AccountSaga implements SagaStep<AccountResponse> {

    private final AuthorizationDomainService authorizationDomainService;
    private final UserRepository userRepository;
    private final AuthorizationOutboxHelper authorizationOutboxHelper;

    public AccountSaga(AuthorizationDomainService authorizationDomainService, UserRepository userRepository, AuthorizationOutboxHelper authorizationOutboxHelper) {
        this.authorizationDomainService = authorizationDomainService;
        this.userRepository = userRepository;
        this.authorizationOutboxHelper = authorizationOutboxHelper;
    }

    @Transactional
    @Override
    public void process(AccountResponse data) {
        Optional<AuthorizationOutboxMessage> accountOutboxMessageResponse = authorizationOutboxHelper.getAuthorizationOutboxMessageBySagaIdAndSagaStatus(UUID.fromString(data.getSagaId()), SagaStatus.STARTED);
        if (accountOutboxMessageResponse.isEmpty()) {
            log.info("An outbox message with saga id: {} is already processed!", data.getSagaId());
            return;
        }

        AuthorizationOutboxMessage accountOutboxMessage = accountOutboxMessageResponse.get();
        Optional<User> userOptional = userRepository.findById(new UserId(UUID.fromString(data.getUserId())));

        if (userOptional.isEmpty()) {
            log.info("User with id: {} not found", data.getUserId());
            throw new AuthorizationDomainException("User with id: " + data.getUserId() + " does not exist");
        }
        User user = userOptional.get();
        authorizationDomainService.associateAccount(user, new AccountId(UUID.fromString(data.getAccountId())));
        userRepository.save(user);
        authorizationOutboxHelper.save(getUpdatedAuthorizationOutboxMessage(accountOutboxMessage, SagaStatus.SUCCEEDED));

        log.info("Account with id: {} has been associated to user with id: {}", data.getAccountId(), data.getUserId());
    }

    @Override
    public void rollback(AccountResponse data) {

    }

    private AuthorizationOutboxMessage getUpdatedAuthorizationOutboxMessage(AuthorizationOutboxMessage message, SagaStatus sagaStatus) {
        message.setProcessedAt(ZonedDateTime.now(ZoneId.of("UTC")));
        message.setSagaStatus(sagaStatus);
        return message;
    }
}
