package com.banking.system.authorization.service.dataaccess.repository;

import com.banking.system.authorization.service.dataaccess.entity.AuthorizationOutboxJpaEntity;
import com.banking.system.outbox.model.OutboxStatus;
import com.banking.system.saga.SagaStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface AuthorizationOutboxJpaRepository
        extends JpaRepository<AuthorizationOutboxJpaEntity, UUID> {

    List<AuthorizationOutboxJpaEntity> findByOutboxStatus(OutboxStatus outboxStatus);

    Optional<AuthorizationOutboxJpaEntity> findBySagaIdAndOutboxStatus(UUID sagaId,
                                                                        OutboxStatus outboxStatus);

    @Modifying
    void deleteByOutboxStatus(OutboxStatus outboxStatus);

    Optional<AuthorizationOutboxJpaEntity> findByTypeAndSagaIdAndSagaStatusIn(String type,
                                                                     UUID sagaId,
                                                                     List<SagaStatus> sagaStatus);
}
