package com.banking.system.outbox.scheduler;

/**
 * Contract for schedulers that process outbox messages.
 * Implementations read STARTED outbox records and publish them.
 */
public interface OutboxScheduler {
    void processOutboxMessages();
}
