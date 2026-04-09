package com.banking.system.account.service.domain.service;

import com.banking.system.account.service.domain.entity.Account;
import com.banking.system.account.service.domain.event.AccountCreatedEvent;
import com.banking.system.account.service.domain.event.BalanceReservedEvent;
import com.banking.system.account.service.domain.valueobject.Money;
import com.banking.system.account.service.domain.valueobject.ReservationId;
import com.banking.system.account.service.domain.valueobject.TransferId;

public interface AccountDomainService {

    AccountCreatedEvent validateAndInitiateAccountCreation(Account account);

    BalanceReservedEvent reserveBalance(Account account, Money amount, TransferId transferId);

    void confirmReservation(Account account, ReservationId reservationId);

    void releaseReservation(Account account, ReservationId reservationId);
}
