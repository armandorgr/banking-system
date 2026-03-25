package com.banking.system.saga;

/**
 * Possible states of a SAGA execution.
 */
public enum SagaStatus {
    STARTED,
    PROCESSING,
    SUCCEEDED,
    COMPENSATING,
    COMPENSATED,
    FAILED
}
