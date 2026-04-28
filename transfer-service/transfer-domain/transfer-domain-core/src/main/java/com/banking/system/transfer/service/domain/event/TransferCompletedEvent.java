package com.banking.system.transfer.service.domain.event;

import com.banking.system.common.domain.event.DomainEvent;
import com.banking.system.transfer.service.domain.entity.Transfer;
import com.banking.system.transfer.service.domain.valueobject.TransferId;

import java.time.ZonedDateTime;

public class TransferCompletedEvent implements DomainEvent<Transfer> {
    private final TransferId transferId;
    private final ZonedDateTime createdAt;

    public TransferCompletedEvent(TransferId transferId, ZonedDateTime createdAt) {
        this.transferId = transferId;
        this.createdAt = createdAt;
    }

    public TransferId getTransferId() {
        return transferId;
    }

    @Override
    public ZonedDateTime getCreatedAt() {
        return createdAt;
    }
}
