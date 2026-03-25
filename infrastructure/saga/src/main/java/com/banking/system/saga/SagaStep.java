package com.banking.system.saga;

/**
 * Represents a single step within a SAGA.
 * Each step has a process (forward) and rollback (compensating) action.
 *
 * @param <T> the type of data this step processes
 */
public interface SagaStep<T> {

    /**
     * Executes the forward action of this step.
     */
    void process(T data);

    /**
     * Executes the compensating (rollback) action if a later step fails.
     */
    void rollback(T data);
}
