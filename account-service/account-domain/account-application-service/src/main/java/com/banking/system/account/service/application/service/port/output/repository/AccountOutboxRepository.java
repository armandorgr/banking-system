package com.banking.system.account.service.application.service.port.output.repository;

import com.banking.system.account.service.application.service.outbox.model.AccountOutboxMessage;
import com.banking.system.outbox.model.OutboxStatus;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AccountOutboxRepository {

    AccountOutboxMessage save(AccountOutboxMessage message);

    List<AccountOutboxMessage> findByOutboxStatus(OutboxStatus status);

    Optional<AccountOutboxMessage> findBySagaIdAndOutboxStatus(UUID sagaId, OutboxStatus status);

    void deleteByOutboxStatus(OutboxStatus status);
}
