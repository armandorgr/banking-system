package com.banking.system.authorization.service.application.service;

import com.banking.system.authorization.service.application.service.dto.response.AccountResponse;
import com.banking.system.authorization.service.application.service.port.input.message.listener.AccountResponseMessageListener;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

@Slf4j
@Validated
@Service
public class AccountResponseMessageListenerImpl implements AccountResponseMessageListener {

    private final AccountSaga accountSaga;

    public AccountResponseMessageListenerImpl(AccountSaga accountSaga) {
        this.accountSaga = accountSaga;
    }

    @Override
    public void accountCreated(AccountResponse accountResponse) {
        accountSaga.process(accountResponse);
        log.info("Account saga process operation is completed for user: {}", accountResponse.getUserId());
    }

    @Override
    public void accountNotCreated(AccountResponse accountResponse) {
        accountSaga.rollback(accountResponse);
        log.info("User is roll backed for user with id: {}", accountResponse.getUserId());
    }
}
