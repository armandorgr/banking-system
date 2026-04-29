package com.banking.system.account.service.dataaccess.adapter;

import com.banking.system.account.service.application.service.port.output.repository.AccountRepository;
import com.banking.system.account.service.dataaccess.mapper.DataAccessMapper;
import com.banking.system.account.service.dataaccess.repository.AccountJpaRepository;
import com.banking.system.account.service.dataaccess.repository.BalanceReservationJpaRepository;
import com.banking.system.account.service.domain.entity.Account;
import com.banking.system.account.service.domain.entity.BalanceReservation;
import com.banking.system.account.service.domain.valueobject.AccountId;
import com.banking.system.account.service.domain.valueobject.ReservationStatus;
import com.banking.system.common.domain.valueobject.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class AccountRepositoryAdapter implements AccountRepository {

    private final AccountJpaRepository jpaRepository;
    private final BalanceReservationJpaRepository reservationJpaRepository;
    private final DataAccessMapper mapper;

    @Override
    public Account save(Account account) {
        return mapper.jpaToAccount(
                jpaRepository.save(mapper.accountToJpa(account)));
    }

    /**
     * Loads the Account aggregate together with its PENDING reservations so
     * domain operations like {@code confirmReservation} / {@code releaseReservation}
     * can locate them in the in-memory aggregate.
     */
    @Override
    public Optional<Account> findById(AccountId accountId) {
        return jpaRepository.findById(accountId.getValue())
                .map(jpa -> mapper.jpaToAccount(jpa, loadPendingReservations(jpa.getId())));
    }

    @Override
    public Optional<Account> findByUserId(UserId userId) {
        return jpaRepository.findByUserId(userId.getValue())
                .map(jpa -> mapper.jpaToAccount(jpa, loadPendingReservations(jpa.getId())));
    }

    private List<BalanceReservation> loadPendingReservations(UUID accountId) {
        return reservationJpaRepository
                .findByAccountIdAndStatus(accountId, ReservationStatus.PENDING.name())
                .stream()
                .map(mapper::jpaToReservation)
                .collect(Collectors.toList());
    }
}
