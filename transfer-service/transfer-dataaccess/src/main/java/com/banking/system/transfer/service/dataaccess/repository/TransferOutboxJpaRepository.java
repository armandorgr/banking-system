package com.banking.system.transfer.service.dataaccess.repository;

import com.banking.system.outbox.model.OutboxStatus;
import com.banking.system.saga.SagaStatus;
import com.banking.system.transfer.service.dataaccess.entity.TransferOutboxJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface TransferOutboxJpaRepository extends JpaRepository<TransferOutboxJpaEntity, UUID> {

    List<TransferOutboxJpaEntity> findByOutboxStatus(OutboxStatus outboxStatus);

    Optional<List<TransferOutboxJpaEntity>> findByTypeAndOutboxStatusAndSagaStatusIn(
            String type,
            OutboxStatus outboxStatus,
            List<SagaStatus> sagaStatus
    );

    Optional<TransferOutboxJpaEntity> findByTypeAndSagaIdAndSagaStatusIn(
            String type,
            UUID sagaId,
            List<SagaStatus> sagaStatus
    );

    @Modifying
    void deleteByOutboxStatus(OutboxStatus outboxStatus);

    @Modifying
    void deleteByTypeAndOutboxStatusAndSagaStatusIn(String type, OutboxStatus outboxStatus, List<SagaStatus> sagaStatus);
}
