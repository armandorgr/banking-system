package com.banking.system.account.service.dataaccess.adapter;

import com.banking.system.account.service.application.service.port.output.repository.BalanceReservationRepository;
import com.banking.system.account.service.dataaccess.mapper.DataAccessMapper;
import com.banking.system.account.service.dataaccess.repository.BalanceReservationJpaRepository;
import com.banking.system.account.service.domain.entity.BalanceReservation;
import com.banking.system.account.service.domain.valueobject.AccountId;
import com.banking.system.account.service.domain.valueobject.ReservationId;
import com.banking.system.account.service.domain.valueobject.ReservationStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class BalanceReservationRepositoryAdapter implements BalanceReservationRepository {

    private final BalanceReservationJpaRepository jpaRepository;
    private final DataAccessMapper mapper;

    @Override
    public BalanceReservation save(BalanceReservation reservation) {
        return mapper.jpaToReservation(
                jpaRepository.save(mapper.reservationToJpa(reservation)));
    }

    @Override
    public Optional<BalanceReservation> findById(ReservationId reservationId) {
        return jpaRepository.findById(reservationId.getValue())
                .map(mapper::jpaToReservation);
    }

    @Override
    public List<BalanceReservation> findPendingByAccountId(AccountId accountId) {
        return jpaRepository.findByAccountIdAndStatus(
                        accountId.getValue(), ReservationStatus.PENDING.name())
                .stream()
                .map(mapper::jpaToReservation)
                .collect(Collectors.toList());
    }

    @Override
    public void deleteById(ReservationId reservationId) {
        jpaRepository.deleteById(reservationId.getValue());
    }
}
