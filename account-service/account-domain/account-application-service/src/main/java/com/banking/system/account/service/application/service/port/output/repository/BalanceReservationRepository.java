package com.banking.system.account.service.application.service.port.output.repository;

import com.banking.system.account.service.domain.entity.BalanceReservation;
import com.banking.system.account.service.domain.valueobject.AccountId;
import com.banking.system.account.service.domain.valueobject.ReservationId;

import java.util.List;
import java.util.Optional;

public interface BalanceReservationRepository {

    BalanceReservation save(BalanceReservation reservation);

    Optional<BalanceReservation> findById(ReservationId reservationId);

    List<BalanceReservation> findPendingByAccountId(AccountId accountId);

    void deleteById(ReservationId reservationId);
}
