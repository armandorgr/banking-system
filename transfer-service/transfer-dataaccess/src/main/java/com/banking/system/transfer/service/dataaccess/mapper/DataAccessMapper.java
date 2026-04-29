package com.banking.system.transfer.service.dataaccess.mapper;

import com.banking.system.common.domain.valueobject.Money;
import com.banking.system.transfer.service.application.service.outbox.model.TransferOutboxMessage;
import com.banking.system.transfer.service.dataaccess.entity.TransferJpaEntity;
import com.banking.system.transfer.service.dataaccess.entity.TransferOutboxJpaEntity;
import com.banking.system.transfer.service.domain.entity.Transfer;
import com.banking.system.transfer.service.domain.valueobject.AccountId;
import com.banking.system.transfer.service.domain.valueobject.TransferId;
import com.banking.system.transfer.service.domain.valueobject.TransferStatus;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface DataAccessMapper {
    default TransferJpaEntity transferToJpa(Transfer transfer) {
        return TransferJpaEntity.builder()
                .id(transfer.getId() != null ? transfer.getId().getValue() : null)
                .fromAccountId(transfer.getFromAccountId().getValue())
                .toAccountId(transfer.getToAccountId().getValue())
                .amount(transfer.getAmount().getAmount())
                .status(transfer.getStatus().name())
                .createdAt(transfer.getCreadtedAt())
                .updatedAt(transfer.getUpdatedAt())
                .build();
    }

    default Transfer jpaToTransfer(TransferJpaEntity jpa) {
        return Transfer.Builder.builder()
                .id(new TransferId(jpa.getId()))
                .fromAccountId(new AccountId(jpa.getFromAccountId()))
                .toAccountId(new AccountId(jpa.getToAccountId()))
                .amount(new Money(jpa.getAmount()))
                .status(TransferStatus.valueOf(jpa.getStatus()))
                .creadtedAt(jpa.getCreatedAt())
                .updatedAt(jpa.getUpdatedAt())
                .build();
    }

    default TransferOutboxJpaEntity transferOutboxMessageToOutboxEntity(TransferOutboxMessage outboxMessage) {
        return TransferOutboxJpaEntity.builder()
                .id(outboxMessage.getId())
                .sagaId(outboxMessage.getSagaId())
                .createdAt(outboxMessage.getCreatedAt())
                .processedAt(outboxMessage.getProcessedAt())
                .type(outboxMessage.getType())
                .payload(outboxMessage.getPayload())
                .outboxStatus(outboxMessage.getOutboxStatus())
                .sagaStatus(outboxMessage.getSagaStatus())
                .version(outboxMessage.getVersion()).build();
    }

    default TransferOutboxMessage transferOutboxEntityToTransferOutboxMessage(TransferOutboxJpaEntity transferOutboxJpaEntity) {
        return TransferOutboxMessage.builder()
                .id(transferOutboxJpaEntity.getId())
                .sagaId(transferOutboxJpaEntity.getSagaId())
                .createdAt(transferOutboxJpaEntity.getCreatedAt())
                .processedAt(transferOutboxJpaEntity.getProcessedAt())
                .type(transferOutboxJpaEntity.getType())
                .payload(transferOutboxJpaEntity.getPayload())
                .outboxStatus(transferOutboxJpaEntity.getOutboxStatus())
                .sagaStatus(transferOutboxJpaEntity.getSagaStatus())
                .version(transferOutboxJpaEntity.getVersion()).build();
    }
}
