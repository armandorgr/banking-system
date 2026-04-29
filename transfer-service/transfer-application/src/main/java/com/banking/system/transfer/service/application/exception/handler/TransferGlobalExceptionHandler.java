package com.banking.system.transfer.service.application.exception.handler;

import com.banking.system.common.application.exception.ErrorDTO;
import com.banking.system.common.application.handler.GlobalExceptionHandler;
import com.banking.system.transfer.service.application.rest.TransferController;
import com.banking.system.transfer.service.domain.exception.TransferDomainException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@Slf4j
@RestControllerAdvice(assignableTypes = TransferController.class)
@Order(Ordered.HIGHEST_PRECEDENCE)
public class TransferGlobalExceptionHandler extends GlobalExceptionHandler {

    @ExceptionHandler(TransferDomainException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorDTO handleTransferDomainException(TransferDomainException ex) {
        log.warn("Transfer domain exception: {}", ex.getMessage());
        return ErrorDTO.of("TRANSFER_ERROR", ex.getMessage());
    }
}
