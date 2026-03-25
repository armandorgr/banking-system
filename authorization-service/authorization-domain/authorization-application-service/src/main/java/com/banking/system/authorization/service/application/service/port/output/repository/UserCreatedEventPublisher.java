package com.banking.system.authorization.service.application.service.port.output.repository;

import com.banking.system.authorization.service.application.service.outbox.model.AuthorizationOutboxMessage;
import com.banking.system.outbox.model.OutboxStatus;

import java.util.function.BiConsumer;

/**
 * Output port: publishes a UserCreated event to the message broker.
 * Implemented by the messaging adapter (Kafka).
 */
public interface UserCreatedEventPublisher {

    /**
     * @param outboxMessage the outbox message to publish
     * @param callback      invoked with (message, newStatus) after send attempt
     */
    void publish(AuthorizationOutboxMessage outboxMessage,
                 BiConsumer<AuthorizationOutboxMessage, OutboxStatus> callback);
}
