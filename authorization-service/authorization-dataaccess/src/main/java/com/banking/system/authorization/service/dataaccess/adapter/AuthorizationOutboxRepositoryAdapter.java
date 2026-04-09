package com.banking.system.authorization.service.dataaccess.adapter;

import com.banking.system.authorization.service.application.service.outbox.model.AuthorizationOutboxMessage;
import com.banking.system.authorization.service.application.service.port.output.repository.AuthorizationOutboxRepository;
import com.banking.system.authorization.service.dataaccess.mapper.DataAccessMapper;
import com.banking.system.authorization.service.dataaccess.repository.AuthorizationOutboxJpaRepository;
import com.banking.system.outbox.model.OutboxStatus;
import com.banking.system.saga.SagaStatus;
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
public class AuthorizationOutboxRepositoryAdapter implements AuthorizationOutboxRepository {

    private final AuthorizationOutboxJpaRepository jpaRepository;
    private final DataAccessMapper mapper;

    @Override
    public AuthorizationOutboxMessage save(AuthorizationOutboxMessage msg) {
        return mapper.jpaToOutboxMessage(
                jpaRepository.save(mapper.outboxMessageToJpa(msg)));
    }

    @Override
    public List<AuthorizationOutboxMessage> findByOutboxStatus(OutboxStatus outboxStatus) {
        return jpaRepository.findByOutboxStatus(outboxStatus)
                .stream()
                .map(mapper::jpaToOutboxMessage)
                .collect(Collectors.toList());
    }

    @Override
    public Optional<AuthorizationOutboxMessage> findBySagaIdAndOutboxStatus(
            UUID sagaId, OutboxStatus outboxStatus) {
        return jpaRepository.findBySagaIdAndOutboxStatus(sagaId, outboxStatus)
                .map(mapper::jpaToOutboxMessage);
    }

    @Override
    @Transactional
    public void deleteByOutboxStatus(OutboxStatus outboxStatus) {
        jpaRepository.deleteByOutboxStatus(outboxStatus);
    }

    @Override
    public Optional<AuthorizationOutboxMessage> findByTypeAndSagaIdAndSagaStatus(String type, UUID sagaId, SagaStatus... sagaStatus) {
        return jpaRepository.findByTypeAndSagaIdAndSagaStatusIn(type, sagaId, Arrays.asList(sagaStatus))
                .map(mapper::jpaToOutboxMessage);
    }
}
