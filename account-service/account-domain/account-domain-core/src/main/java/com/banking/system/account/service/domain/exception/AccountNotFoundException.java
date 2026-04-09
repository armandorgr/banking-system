package com.banking.system.account.service.domain.exception;

import com.banking.system.common.domain.exception.DomainException;

public class AccountNotFoundException extends DomainException {

    public AccountNotFoundException(String message) {
        super(message);
    }

    public AccountNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}
