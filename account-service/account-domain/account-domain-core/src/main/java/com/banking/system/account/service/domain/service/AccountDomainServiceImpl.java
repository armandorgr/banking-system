package com.banking.system.account.service.domain.service;

import com.banking.system.account.service.domain.entity.Account;
import com.banking.system.account.service.domain.entity.BalanceReservation;
import com.banking.system.account.service.domain.event.AccountCreatedEvent;
import com.banking.system.account.service.domain.event.BalanceReservedEvent;
import com.banking.system.common.domain.valueobject.Money;
import com.banking.system.account.service.domain.valueobject.ReservationId;
import com.banking.system.account.service.domain.valueobject.TransferId;

public class AccountDomainServiceImpl implements AccountDomainService {

    @Override
    public AccountCreatedEvent validateAndInitiateAccountCreation(Account account) {
        account.initializeAccount();
        return (AccountCreatedEvent) account.getDomainEvents()
                .get(account.getDomainEvents().size() - 1);
    }

    @Override
    public BalanceReservedEvent reserveBalance(Account account, Money amount,
                                                TransferId transferId) {
        account.reserveBalance(amount, transferId);
        return (BalanceReservedEvent) account.getDomainEvents()
                .get(account.getDomainEvents().size() - 1);
    }

    @Override
    public BalanceReservation confirmReservation(Account account, ReservationId reservationId) {
        return account.confirmReservation(reservationId);
    }

    @Override
    public BalanceReservation releaseReservation(Account account, ReservationId reservationId) {
        return account.releaseReservation(reservationId);
    }
}
