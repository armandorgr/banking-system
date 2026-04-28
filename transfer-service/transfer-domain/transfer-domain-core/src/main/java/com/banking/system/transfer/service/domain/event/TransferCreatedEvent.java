package com.banking.system.transfer.service.domain.event;

import com.banking.system.common.domain.event.DomainEvent;
import com.banking.system.transfer.service.domain.entity.Transfer;
import com.banking.system.transfer.service.domain.valueobject.AccountId;
import com.banking.system.transfer.service.domain.valueobject.TransferId;
import com.banking.system.common.domain.valueobject.Money;
import java.time.ZonedDateTime;

public class TransferCreatedEvent implements DomainEvent<Transfer> {
    private final TransferId transferId;
    private final AccountId fromAccountId;
    private final AccountId toAccountId;
    private final Money amount;
    private final ZonedDateTime createdAt;

    public TransferCreatedEvent(TransferId transferId, AccountId fromAccountId, AccountId toAccountId, Money amount, ZonedDateTime createdAt) {
        this.transferId = transferId;
        this.fromAccountId = fromAccountId;
        this.toAccountId = toAccountId;
        this.amount = amount;
        this.createdAt = createdAt;
    }

    public TransferId getTransferId() {
        return transferId;
    }

    public AccountId getFromAccountId() {
        return fromAccountId;
    }

    public AccountId getToAccountId() {
        return toAccountId;
    }

    public Money getAmount() {
        return amount;
    }

    @Override
    public ZonedDateTime getCreatedAt() {
        return createdAt;
    }
}
