package com.banking.system.common.domain.exception;

/**
 * Base exception for all domain-level business rule violations.
 * Should NOT carry HTTP status codes — that mapping happens in the application layer.
 */
public class DomainException extends RuntimeException {

    public DomainException(String message) {
        super(message);
    }

    public DomainException(String message, Throwable cause) {
        super(message, cause);
    }
}
