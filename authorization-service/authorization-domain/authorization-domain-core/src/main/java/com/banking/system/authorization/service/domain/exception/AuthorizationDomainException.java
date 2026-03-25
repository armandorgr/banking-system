package com.banking.system.authorization.service.domain.exception;

import com.banking.system.common.domain.exception.DomainException;

/**
 * Domain exception specific to the Authorization bounded context.
 */
public class AuthorizationDomainException extends DomainException {

    public AuthorizationDomainException(String message) {
        super(message);
    }

    public AuthorizationDomainException(String message, Throwable cause) {
        super(message, cause);
    }
}
