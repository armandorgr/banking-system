package com.banking.system.account.service.application.service;

import com.banking.system.account.service.application.service.dto.request.CreateAccountRequest;
import com.banking.system.account.service.application.service.dto.request.ReserveBalanceCommand;
import com.banking.system.account.service.application.service.dto.response.BalanceReservedResponse;
import com.banking.system.account.service.application.service.dto.response.CreateAccountResponse;
import com.banking.system.account.service.application.service.helper.AccountOutboxHelper;
import com.banking.system.account.service.application.service.mapper.AccountDomainMapper;
import com.banking.system.account.service.application.service.outbox.model.AccountCreatedEventPayload;
import com.banking.system.account.service.application.service.port.input.service.AccountCommandService;
import com.banking.system.account.service.application.service.port.output.repository.AccountRepository;
import com.banking.system.account.service.application.service.port.output.repository.BalanceReservationRepository;
import com.banking.system.account.service.domain.entity.Account;
import com.banking.system.account.service.domain.entity.BalanceReservation;
import com.banking.system.account.service.domain.event.AccountCreatedEvent;
import com.banking.system.account.service.domain.event.BalanceReservedEvent;
import com.banking.system.account.service.domain.exception.AccountNotFoundException;
import com.banking.system.account.service.domain.service.AccountDomainService;
import com.banking.system.account.service.domain.valueobject.AccountId;
import com.banking.system.account.service.domain.valueobject.Money;
import com.banking.system.account.service.domain.valueobject.ReservationId;
import com.banking.system.account.service.domain.valueobject.TransferId;
import com.banking.system.outbox.model.OutboxStatus;
import com.banking.system.saga.SagaStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class AccountCommandServiceImpl implements AccountCommandService {

    private final AccountDomainService accountDomainService;
    private final AccountDomainMapper accountDomainMapper;
    private final AccountOutboxHelper accountOutboxHelper;
    private final AccountRepository accountRepository;
    private final BalanceReservationRepository balanceReservationRepository;

    @Override
    @Transactional
    public CreateAccountResponse createAccount(CreateAccountRequest request) {
        log.info("Creating account for user: {}", request.getUserId());

        Account account = accountDomainMapper.createAccountRequestToAccount(request);
        AccountCreatedEvent event = accountDomainService.validateAndInitiateAccountCreation(account);

        Account savedAccount = accountRepository.save(event.getAccount());
        log.info("Account created with id: {}", savedAccount.getId().getValue());

        AccountCreatedEventPayload payload = accountDomainMapper.accountCreatedEventToPayload(event);
        accountOutboxHelper.saveAccountCreatedOutboxMessage(event, payload, UUID.randomUUID(), SagaStatus.STARTED, OutboxStatus.STARTED);

        return accountDomainMapper.accountToCreateAccountResponse(savedAccount);
    }

    @Override
    @Transactional
    public BalanceReservedResponse reserveBalance(ReserveBalanceCommand command) {
        log.info("Reserving balance for account: {}, amount: {}, transferId: {}",
                command.getAccountId(), command.getAmount(), command.getTransferId());

        Account account = findAccountById(command.getAccountId());

        List<BalanceReservation> pendingReservations =
                balanceReservationRepository.findPendingByAccountId(account.getId());
        pendingReservations.forEach((balanceReservation) -> {
            account.reserveBalance(balanceReservation.getAmount(), balanceReservation.getTransferId());
        });

        BalanceReservedEvent event = accountDomainService.reserveBalance(
                account,
                Money.of(command.getAmount()),
                TransferId.of(command.getTransferId()));

        BalanceReservation savedReservation = balanceReservationRepository.save(event.getReservation());
        accountRepository.save(event.getAccount());

        log.info("Balance reserved with reservation id: {}", savedReservation.getId().getValue());
        return accountDomainMapper.toBalanceReservedResponse(savedReservation);
    }

    @Override
    @Transactional
    public void confirmReservation(UUID reservationId) {
        log.info("Confirming reservation: {}", reservationId);

        BalanceReservation reservation = findReservationById(reservationId);
        Account account = findAccountById(reservation.getAccountId().getValue());

        accountDomainService.confirmReservation(account, reservation.getId());

        accountRepository.save(account);
        balanceReservationRepository.save(reservation);

        log.info("Reservation confirmed: {}", reservationId);
    }

    @Override
    @Transactional
    public void releaseReservation(UUID reservationId) {
        log.info("Releasing reservation: {}", reservationId);

        BalanceReservation reservation = findReservationById(reservationId);
        Account account = findAccountById(reservation.getAccountId().getValue());

        accountDomainService.releaseReservation(account, reservation.getId());

        accountRepository.save(account);
        balanceReservationRepository.deleteById(reservation.getId());

        log.info("Reservation released: {}", reservationId);
    }

    private Account findAccountById(UUID accountId) {
        return accountRepository.findById(AccountId.of(accountId))
                .orElseThrow(() -> new AccountNotFoundException(
                        "Account not found with id: " + accountId));
    }

    private BalanceReservation findReservationById(UUID reservationId) {
        return balanceReservationRepository.findById(ReservationId.of(reservationId))
                .orElseThrow(() -> new AccountNotFoundException(
                        "Reservation not found with id: " + reservationId));
    }
}
