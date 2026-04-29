package com.banking.system.transfer.service.dataaccess.adapter;

import com.banking.system.outbox.model.OutboxStatus;
import com.banking.system.saga.SagaStatus;
import com.banking.system.transfer.service.application.service.outbox.model.TransferOutboxMessage;
import com.banking.system.transfer.service.application.service.port.output.repository.TransferOutboxRepository;
import com.banking.system.transfer.service.dataaccess.exception.TransferOutboxMessageNotFoundException;
import com.banking.system.transfer.service.dataaccess.mapper.DataAccessMapper;
import com.banking.system.transfer.service.dataaccess.repository.TransferOutboxJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class TransferOutboxRepositoryAdapter implements TransferOutboxRepository {

    private final TransferOutboxJpaRepository repository;
    private final DataAccessMapper mapper;

    @Override
    public TransferOutboxMessage save(TransferOutboxMessage message) {
        return mapper.transferOutboxEntityToTransferOutboxMessage(repository.save(mapper.transferOutboxMessageToOutboxEntity(message)));
    }

    @Override
    public List<TransferOutboxMessage> findByOutboxStatus(OutboxStatus outboxStatus) {
        return repository.findByOutboxStatus(outboxStatus).stream()
                .map(mapper::transferOutboxEntityToTransferOutboxMessage)
                .collect(Collectors.toList());
    }

    @Override
    public Optional<List<TransferOutboxMessage>> findByTypeAndOutboxStatusAndSagaStatus(String type, OutboxStatus outboxStatus, SagaStatus... sagaStatus) {
        return Optional.of(repository.findByTypeAndOutboxStatusAndSagaStatusIn(type, outboxStatus, Arrays.asList(sagaStatus)).orElseThrow(
                        () -> new TransferOutboxMessageNotFoundException("Transfer outbox message could not be found for saga type " + type)).stream()
                .map(mapper::transferOutboxEntityToTransferOutboxMessage).collect(Collectors.toList()));
    }

    @Override
    public Optional<TransferOutboxMessage> findByTypeAndSagaIdAndSagaStatus(String type, UUID sagaId, SagaStatus... sagaStatus) {
        return repository.findByTypeAndSagaIdAndSagaStatusIn(type, sagaId, Arrays.asList(sagaStatus)).map(mapper::transferOutboxEntityToTransferOutboxMessage);
    }

    @Override
    @Transactional
    public void deleteByOutboxStatus(OutboxStatus outboxStatus) {
        repository.deleteByOutboxStatus(outboxStatus);
    }

    @Override
    @Transactional
    public void deleteByTypeAndOutboxStatusAndSagaStatus(String type, OutboxStatus outboxStatus, SagaStatus... sagaStatus) {
        repository.deleteByTypeAndOutboxStatusAndSagaStatusIn(type, outboxStatus, Arrays.asList(sagaStatus));
    }
}
