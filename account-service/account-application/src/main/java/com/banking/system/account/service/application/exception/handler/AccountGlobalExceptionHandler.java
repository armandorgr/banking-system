package com.banking.system.account.service.application.exception.handler;

import com.banking.system.account.service.application.rest.AccountController;
import com.banking.system.account.service.domain.exception.AccountDomainException;
import com.banking.system.account.service.domain.exception.AccountNotFoundException;
import com.banking.system.common.application.exception.ErrorDTO;
import com.banking.system.common.application.handler.GlobalExceptionHandler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@Slf4j
@RestControllerAdvice(assignableTypes = AccountController.class)
@Order(Ordered.HIGHEST_PRECEDENCE)
public class AccountGlobalExceptionHandler extends GlobalExceptionHandler {

    @ExceptionHandler(AccountDomainException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorDTO handleAccountDomainException(AccountDomainException ex) {
        log.warn("Account domain exception: {}", ex.getMessage());
        return ErrorDTO.of("ACCOUNT_ERROR", ex.getMessage());
    }

    @ExceptionHandler(AccountNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ErrorDTO handleAccountNotFoundException(AccountNotFoundException ex) {
        log.warn("Account not found: {}", ex.getMessage());
        return ErrorDTO.of("NOT_FOUND", ex.getMessage());
    }
}
