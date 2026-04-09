package com.banking.system.authorization.service.application.service.port.output.repository;

import com.banking.system.authorization.service.application.service.outbox.model.AuthorizationOutboxMessage;
import com.banking.system.outbox.model.OutboxStatus;
import com.banking.system.saga.SagaStatus;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Output port: contract for Outbox message persistence.
 */
public interface AuthorizationOutboxRepository {

    AuthorizationOutboxMessage save(AuthorizationOutboxMessage outboxMessage);

    List<AuthorizationOutboxMessage> findByOutboxStatus(OutboxStatus outboxStatus);

    Optional<AuthorizationOutboxMessage> findBySagaIdAndOutboxStatus(UUID sagaId,
                                                                      OutboxStatus outboxStatus);

    void deleteByOutboxStatus(OutboxStatus outboxStatus);

    Optional<AuthorizationOutboxMessage> findByTypeAndSagaIdAndSagaStatus(String type,
                                                                         UUID sagaId,
                                                                         SagaStatus... sagaStatus);
}
