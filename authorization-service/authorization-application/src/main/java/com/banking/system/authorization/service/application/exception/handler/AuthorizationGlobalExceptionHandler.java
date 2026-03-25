package com.banking.system.authorization.service.application.exception.handler;

import com.banking.system.authorization.service.application.rest.AuthorizationController;
import com.banking.system.authorization.service.domain.exception.AuthorizationDomainException;
import com.banking.system.authorization.service.domain.exception.AuthorizationNotFoundException;
import com.banking.system.common.application.exception.ErrorDTO;
import com.banking.system.common.application.handler.GlobalExceptionHandler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Extends the common GlobalExceptionHandler with authorization-specific exceptions.
 */
@Slf4j
@RestControllerAdvice(assignableTypes = AuthorizationController.class)
@Order(Ordered.HIGHEST_PRECEDENCE)
public class AuthorizationGlobalExceptionHandler extends GlobalExceptionHandler {

    @ExceptionHandler(AuthorizationDomainException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorDTO handleAuthorizationDomainException(AuthorizationDomainException ex) {
        log.warn("Authorization domain exception: {}", ex.getMessage());
        return ErrorDTO.of("AUTHORIZATION_ERROR", ex.getMessage());
    }

    @ExceptionHandler(AuthorizationNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ErrorDTO handleAuthorizationNotFoundException(AuthorizationNotFoundException ex) {
        log.warn("Authorization not found: {}", ex.getMessage());
        return ErrorDTO.of("NOT_FOUND", ex.getMessage());
    }
}
