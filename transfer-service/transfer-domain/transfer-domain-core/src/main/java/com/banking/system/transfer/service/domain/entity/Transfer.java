package com.banking.system.transfer.service.domain.entity;

import com.banking.system.common.domain.entity.AggregateRoot;
import com.banking.system.transfer.service.domain.event.TransferCompletedEvent;
import com.banking.system.transfer.service.domain.event.TransferCreatedEvent;
import com.banking.system.transfer.service.domain.event.TransferFailedEvent;
import com.banking.system.transfer.service.domain.exception.TransferDomainException;
import com.banking.system.transfer.service.domain.valueobject.AccountId;
import com.banking.system.transfer.service.domain.valueobject.TransferId;
import com.banking.system.common.domain.valueobject.Money;
import com.banking.system.transfer.service.domain.valueobject.TransferStatus;

import java.time.ZonedDateTime;

public class Transfer extends AggregateRoot<TransferId> {
    private final AccountId fromAccountId;
    private final AccountId toAccountId;
    private final Money amount;
    private TransferStatus status;
    private ZonedDateTime creadtedAt;
    private ZonedDateTime updatedAt;

    private Transfer(Builder builder) {
        super.setId(builder.id);
        fromAccountId = builder.fromAccountId;
        toAccountId = builder.toAccountId;
        amount = builder.amount;
        status = builder.status;
        creadtedAt = builder.createdAt;
        updatedAt = builder.updatedAt;
    }

    public TransferCreatedEvent initializeTransfer() {
        validateTransfer();
        this.status = TransferStatus.PENDING;
        this.creadtedAt = ZonedDateTime.now();
        this.updatedAt = ZonedDateTime.now();
        TransferCreatedEvent event = new TransferCreatedEvent(this.getId(), fromAccountId, toAccountId, amount, creadtedAt);
        addDomainEvent(event);
        return event;
    }

    public void markReserved() {
        if (this.status != TransferStatus.PENDING) {
            throw new TransferDomainException("Transfer must be PENDING to be marked as RESERVED. Current status: " + this.status);
        }
        this.status = TransferStatus.RESERVED;
        this.updatedAt = ZonedDateTime.now();
    }

    public TransferCompletedEvent complete() {
        if (this.status != TransferStatus.RESERVED) {
            throw new TransferDomainException("Transfer must be RESERVED to be completed. Current status: " + this.status);
        }
        this.status = TransferStatus.COMPLETED;
        this.updatedAt = ZonedDateTime.now();
        TransferCompletedEvent event = new TransferCompletedEvent(this.getId(), ZonedDateTime.now());
        addDomainEvent(event);
        return event;
    }

    public TransferFailedEvent fail(String reason) {
        this.status = TransferStatus.FAILED;
        this.updatedAt = ZonedDateTime.now();
        TransferFailedEvent event = new TransferFailedEvent(this.getId(), reason);
        addDomainEvent(event);
        return event;
    }

    private void validateTransfer() {
        if (amount.isZero()) {
            throw new TransferDomainException("Transfer amount can not be 0");
        }
        if (fromAccountId.equals(toAccountId)) {
            throw new TransferDomainException("FromAccountId can not be the same as ToAccountId");
        }
    }

    public TransferId getId() {
        return super.getId();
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

    public TransferStatus getStatus() {
        return status;
    }

    public ZonedDateTime getCreadtedAt() {
        return creadtedAt;
    }

    public ZonedDateTime getUpdatedAt() {
        return updatedAt;
    }


    public static final class Builder {
        private TransferId id;
        private AccountId fromAccountId;
        private AccountId toAccountId;
        private Money amount;
        private TransferStatus status;
        private ZonedDateTime createdAt;
        private ZonedDateTime updatedAt;

        public Builder id(TransferId val) {
            id = val;
            return this;
        }

        public Builder fromAccountId(AccountId val) {
            fromAccountId = val;
            return this;
        }

        public Builder toAccountId(AccountId val) {
            toAccountId = val;
            return this;
        }

        public Builder amount(Money val) {
            amount = val;
            return this;
        }

        public Builder status(TransferStatus val) {
            status = val;
            return this;
        }

        public Builder creadtedAt(ZonedDateTime val) {
            createdAt = val;
            return this;
        }

        public Builder updatedAt(ZonedDateTime val) {
            updatedAt = val;
            return this;
        }

        public Transfer build() {
            return new Transfer(this);
        }

        private Builder() {
        }

        public static Builder builder() {
            return new Builder();
        }
    }
}
