package com.banking.system.account.service.dataaccess.adapter;

import com.banking.system.account.service.application.service.outbox.model.AccountOutboxMessage;
import com.banking.system.account.service.application.service.port.output.repository.AccountOutboxRepository;
import com.banking.system.account.service.dataaccess.mapper.DataAccessMapper;
import com.banking.system.account.service.dataaccess.repository.AccountOutboxJpaRepository;
import com.banking.system.outbox.model.OutboxStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class AccountOutboxRepositoryAdapter implements AccountOutboxRepository {

    private final AccountOutboxJpaRepository jpaRepository;
    private final DataAccessMapper mapper;

    @Override
    public AccountOutboxMessage save(AccountOutboxMessage message) {
        return mapper.jpaToOutboxMessage(
                jpaRepository.save(mapper.outboxMessageToJpa(message)));
    }

    @Override
    public List<AccountOutboxMessage> findByOutboxStatus(OutboxStatus status) {
        return jpaRepository.findByOutboxStatus(status)
                .stream()
                .map(mapper::jpaToOutboxMessage)
                .collect(Collectors.toList());
    }

    @Override
    public Optional<AccountOutboxMessage> findBySagaIdAndOutboxStatus(UUID sagaId,
                                                                        OutboxStatus status) {
        return jpaRepository.findBySagaIdAndOutboxStatus(sagaId, status)
                .map(mapper::jpaToOutboxMessage);
    }

    @Override
    @Transactional
    public void deleteByOutboxStatus(OutboxStatus status) {
        jpaRepository.deleteByOutboxStatus(status);
    }
}
