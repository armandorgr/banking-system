package com.banking.system.transfer.service.dataaccess.exception;

public class TransferOutboxMessageNotFoundException extends RuntimeException {
    public TransferOutboxMessageNotFoundException(String message) {
        super(message);
    }

    public TransferOutboxMessageNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}
