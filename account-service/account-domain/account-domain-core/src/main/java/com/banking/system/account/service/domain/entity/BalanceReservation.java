package com.banking.system.account.service.domain.entity;

import com.banking.system.account.service.domain.valueobject.AccountId;
import com.banking.system.account.service.domain.valueobject.Money;
import com.banking.system.account.service.domain.valueobject.ReservationId;
import com.banking.system.account.service.domain.valueobject.ReservationStatus;
import com.banking.system.account.service.domain.valueobject.TransferId;
import com.banking.system.common.domain.entity.BaseEntity;

import java.time.ZonedDateTime;

public class BalanceReservation extends BaseEntity<ReservationId> {

    private final AccountId accountId;
    private final TransferId transferId;
    private final Money amount;
    private ReservationStatus status;
    private final ZonedDateTime createdAt;

    private BalanceReservation(Builder builder) {
        super.setId(builder.id);
        this.accountId = builder.accountId;
        this.transferId = builder.transferId;
        this.amount = builder.amount;
        this.status = builder.status;
        this.createdAt = builder.createdAt;
    }

    public AccountId getAccountId() {
        return accountId;
    }

    public TransferId getTransferId() {
        return transferId;
    }

    public Money getAmount() {
        return amount;
    }

    public ReservationStatus getStatus() {
        return status;
    }

    public ZonedDateTime getCreatedAt() {
        return createdAt;
    }

    public void confirm() {
        this.status = ReservationStatus.CONFIRMED;
    }

    public void release() {
        this.status = ReservationStatus.RELEASED;
    }

    public boolean isPending() {
        return this.status == ReservationStatus.PENDING;
    }

    public static final class Builder {
        private ReservationId id;
        private AccountId accountId;
        private TransferId transferId;
        private Money amount;
        private ReservationStatus status;
        private ZonedDateTime createdAt;

        private Builder() {
        }

        public static Builder builder() {
            return new Builder();
        }

        public Builder id(ReservationId val) {
            id = val;
            return this;
        }

        public Builder accountId(AccountId val) {
            accountId = val;
            return this;
        }

        public Builder transferId(TransferId val) {
            transferId = val;
            return this;
        }

        public Builder amount(Money val) {
            amount = val;
            return this;
        }

        public Builder status(ReservationStatus val) {
            status = val;
            return this;
        }

        public Builder createdAt(ZonedDateTime val) {
            createdAt = val;
            return this;
        }

        public BalanceReservation build() {
            return new BalanceReservation(this);
        }
    }
}
