package com.banking.system.transfer.service.application.service.port.output.repository;

import com.banking.system.outbox.model.OutboxStatus;
import com.banking.system.saga.SagaStatus;
import com.banking.system.transfer.service.application.service.outbox.model.TransferOutboxMessage;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TransferOutboxRepository {
    TransferOutboxMessage save(TransferOutboxMessage message);

    List<TransferOutboxMessage> findByOutboxStatus(OutboxStatus outboxStatus);

    Optional<List<TransferOutboxMessage>> findByTypeAndOutboxStatusAndSagaStatus(String type, OutboxStatus outboxStatus, SagaStatus... sagaStatus);

    Optional<TransferOutboxMessage> findByTypeAndSagaIdAndSagaStatus(String type, UUID sagaId, SagaStatus... sagaStatus);

    void deleteByOutboxStatus(OutboxStatus outboxStatus);

    void deleteByTypeAndOutboxStatusAndSagaStatus(String type, OutboxStatus outboxStatus, SagaStatus... sagaStatus);
}
