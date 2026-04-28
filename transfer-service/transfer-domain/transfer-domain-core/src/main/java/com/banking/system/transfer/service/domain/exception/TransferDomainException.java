package com.banking.system.transfer.service.domain.exception;

import com.banking.system.common.domain.exception.DomainException;

public class TransferDomainException extends DomainException {
    public TransferDomainException(String message) {
        super(message);
    }

    public TransferDomainException(String message, Throwable cause) {
        super(message, cause);
    }
}
