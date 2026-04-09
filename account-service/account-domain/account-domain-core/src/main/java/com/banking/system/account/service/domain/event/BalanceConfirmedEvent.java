package com.banking.system.account.service.domain.event;

import com.banking.system.account.service.domain.entity.Account;
import com.banking.system.account.service.domain.valueobject.ReservationId;
import com.banking.system.account.service.domain.valueobject.TransferId;
import com.banking.system.common.domain.event.DomainEvent;

import java.time.ZonedDateTime;

public class BalanceConfirmedEvent implements DomainEvent<Account> {

    private final Account account;
    private final ReservationId reservationId;
    private final TransferId transferId;
    private final ZonedDateTime createdAt;

    public BalanceConfirmedEvent(Account account, ReservationId reservationId,
                                 TransferId transferId, ZonedDateTime createdAt) {
        this.account = account;
        this.reservationId = reservationId;
        this.transferId = transferId;
        this.createdAt = createdAt;
    }

    public Account getAccount() {
        return account;
    }

    public ReservationId getReservationId() {
        return reservationId;
    }

    public TransferId getTransferId() {
        return transferId;
    }

    @Override
    public ZonedDateTime getCreatedAt() {
        return createdAt;
    }
}
