package com.banking.system.account.service.domain.event;

import com.banking.system.account.service.domain.entity.Account;
import com.banking.system.common.domain.event.DomainEvent;

import java.time.ZonedDateTime;

public class AccountCreatedEvent implements DomainEvent<Account> {

    private final Account account;
    private final ZonedDateTime createdAt;

    public AccountCreatedEvent(Account account, ZonedDateTime createdAt) {
        this.account = account;
        this.createdAt = createdAt;
    }

    public Account getAccount() {
        return account;
    }

    @Override
    public ZonedDateTime getCreatedAt() {
        return createdAt;
    }
}
