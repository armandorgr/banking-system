package com.banking.system.account.service.dataaccess.repository;

import com.banking.system.account.service.dataaccess.entity.AccountOutboxJpaEntity;
import com.banking.system.outbox.model.OutboxStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface AccountOutboxJpaRepository
        extends JpaRepository<AccountOutboxJpaEntity, UUID> {

    List<AccountOutboxJpaEntity> findByOutboxStatus(OutboxStatus outboxStatus);

    Optional<AccountOutboxJpaEntity> findBySagaIdAndOutboxStatus(UUID sagaId,
                                                                   OutboxStatus outboxStatus);

    @Modifying
    void deleteByOutboxStatus(OutboxStatus outboxStatus);
}
