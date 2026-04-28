package com.banking.system.transfer.service.domain.event;

import com.banking.system.common.domain.event.DomainEvent;
import com.banking.system.transfer.service.domain.entity.Transfer;
import com.banking.system.transfer.service.domain.valueobject.TransferId;

import java.time.ZonedDateTime;

public class TransferFailedEvent implements DomainEvent<Transfer> {
    private final TransferId transferId;
    private final String reason;

    public TransferFailedEvent(TransferId transferId, String reason) {
        this.transferId = transferId;
        this.reason = reason;
    }

    public TransferId getTransferId() {
        return transferId;
    }

    public String getReason() {
        return reason;
    }

    @Override
    public ZonedDateTime getCreatedAt() {
        return null;
    }
}
