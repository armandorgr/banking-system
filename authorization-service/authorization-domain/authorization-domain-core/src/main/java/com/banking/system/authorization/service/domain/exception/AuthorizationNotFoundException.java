package com.banking.system.authorization.service.domain.exception;

import com.banking.system.common.domain.exception.DomainException;

/**
 * Thrown when a requested resource (user, token) is not found.
 * Maps to HTTP 404 in the application layer.
 */
public class AuthorizationNotFoundException extends DomainException {

    public AuthorizationNotFoundException(String message) {
        super(message);
    }
}
