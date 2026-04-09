package com.banking.system.account.service.domain.event;

import com.banking.system.account.service.domain.entity.Account;
import com.banking.system.account.service.domain.valueobject.AccountId;
import com.banking.system.account.service.domain.valueobject.Money;
import com.banking.system.account.service.domain.valueobject.TransferId;
import com.banking.system.common.domain.event.DomainEvent;

import java.time.ZonedDateTime;

public class BalanceReservationFailedEvent implements DomainEvent<Account> {

    private final AccountId accountId;
    private final Money amount;
    private final TransferId transferId;
    private final String reason;
    private final ZonedDateTime createdAt;

    public BalanceReservationFailedEvent(AccountId accountId, Money amount,
                                         TransferId transferId, String reason,
                                         ZonedDateTime createdAt) {
        this.accountId = accountId;
        this.amount = amount;
        this.transferId = transferId;
        this.reason = reason;
        this.createdAt = createdAt;
    }

    public AccountId getAccountId() {
        return accountId;
    }

    public Money getAmount() {
        return amount;
    }

    public TransferId getTransferId() {
        return transferId;
    }

    public String getReason() {
        return reason;
    }

    @Override
    public ZonedDateTime getCreatedAt() {
        return createdAt;
    }
}
