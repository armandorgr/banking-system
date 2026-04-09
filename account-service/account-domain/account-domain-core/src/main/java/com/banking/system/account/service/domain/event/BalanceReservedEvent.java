package com.banking.system.account.service.domain.event;

import com.banking.system.account.service.domain.entity.Account;
import com.banking.system.account.service.domain.entity.BalanceReservation;
import com.banking.system.common.domain.event.DomainEvent;

import java.time.ZonedDateTime;

public class BalanceReservedEvent implements DomainEvent<Account> {

    private final Account account;
    private final BalanceReservation reservation;
    private final ZonedDateTime createdAt;

    public BalanceReservedEvent(Account account, BalanceReservation reservation,
                                ZonedDateTime createdAt) {
        this.account = account;
        this.reservation = reservation;
        this.createdAt = createdAt;
    }

    public Account getAccount() {
        return account;
    }

    public BalanceReservation getReservation() {
        return reservation;
    }

    @Override
    public ZonedDateTime getCreatedAt() {
        return createdAt;
    }
}
