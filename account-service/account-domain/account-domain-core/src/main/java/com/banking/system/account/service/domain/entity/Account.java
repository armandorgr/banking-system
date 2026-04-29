package com.banking.system.account.service.domain.entity;

import com.banking.system.account.service.domain.event.AccountCreatedEvent;
import com.banking.system.account.service.domain.event.BalanceConfirmedEvent;
import com.banking.system.account.service.domain.event.BalanceReleasedEvent;
import com.banking.system.account.service.domain.event.BalanceReservedEvent;
import com.banking.system.account.service.domain.exception.AccountDomainException;
import com.banking.system.account.service.domain.valueobject.AccountId;
import com.banking.system.account.service.domain.valueobject.AccountStatus;
import com.banking.system.common.domain.valueobject.Money;
import com.banking.system.account.service.domain.valueobject.ReservationId;
import com.banking.system.account.service.domain.valueobject.ReservationStatus;
import com.banking.system.account.service.domain.valueobject.TransferId;
import com.banking.system.common.domain.entity.AggregateRoot;
import com.banking.system.common.domain.valueobject.UserId;

import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Account Aggregate Root.
 * Encapsulates all business rules related to account lifecycle and balance management.
 * No Spring/JPA annotations — pure domain object.
 */
public class Account extends AggregateRoot<AccountId> {

    private final UserId userId;
    private Money balance;
    private AccountStatus status;
    private ZonedDateTime createdAt;
    private ZonedDateTime updatedAt;
    private final List<BalanceReservation> reservations;

    private Account(Builder builder) {
        super.setId(builder.id);
        this.userId = builder.userId;
        this.balance = builder.balance;
        this.status = builder.status;
        this.createdAt = builder.createdAt;
        this.updatedAt = builder.updatedAt;
        this.reservations = builder.reservations != null
                ? builder.reservations
                : new ArrayList<>();
    }

    public UserId getUserId() {
        return userId;
    }

    public Money getBalance() {
        return balance;
    }

    public AccountStatus getStatus() {
        return status;
    }

    public ZonedDateTime getCreatedAt() {
        return createdAt;
    }

    public ZonedDateTime getUpdatedAt() {
        return updatedAt;
    }

    public List<BalanceReservation> getReservations() {
        return reservations;
    }

    /**
     * Validates and initialises a brand-new account.
     * Sets status to ACTIVE, balance to ZERO, timestamps to now.
     * Raises an {@link AccountCreatedEvent}.
     */
    public void initializeAccount() {
        validateAccount();
        this.status = AccountStatus.ACTIVE;
        this.balance = Money.ZERO;
        this.createdAt = ZonedDateTime.now();
        this.updatedAt = ZonedDateTime.now();
        addDomainEvent(new AccountCreatedEvent(this, createdAt));
    }

    /**
     * Reserves a given amount from the account balance for a transfer.
     * Checks that the account is ACTIVE and that available balance is sufficient.
     *
     * @param amount     the amount to reserve
     * @param transferId the associated transfer identifier
     * @return the created BalanceReservation
     * @throws AccountDomainException if account is not active or insufficient funds
     */
    public BalanceReservation reserveBalance(Money amount, TransferId transferId) {
        if (status != AccountStatus.ACTIVE) {
            throw new AccountDomainException(
                    "Account is not active. Account id: " + getId().getValue());
        }

        Money availableBalance = getAvailableBalance();
        if (!availableBalance.isGreaterThanOrEqual(amount)) {
            throw new AccountDomainException(
                    "Insufficient available balance. Account id: " + getId().getValue()
                            + ", available: " + availableBalance.getAmount()
                            + ", requested: " + amount.getAmount());
        }

        BalanceReservation reservation = BalanceReservation.Builder.builder()
                .id(ReservationId.of(UUID.randomUUID()))
                .accountId(getId())
                .transferId(transferId)
                .amount(amount)
                .status(ReservationStatus.PENDING)
                .createdAt(ZonedDateTime.now())
                .build();

        reservations.add(reservation);
        this.updatedAt = ZonedDateTime.now();

        addDomainEvent(new BalanceReservedEvent(this, reservation, ZonedDateTime.now()));
        return reservation;
    }

    /**
     * Confirms a pending reservation, deducting the reserved amount from the balance.
     *
     * @param reservationId the reservation to confirm
     * @return the modified reservation (now CONFIRMED) so callers can persist it
     * @throws AccountDomainException if reservation is not found or not pending
     */
    public BalanceReservation confirmReservation(ReservationId reservationId) {
        BalanceReservation reservation = findPendingReservation(reservationId);
        reservation.confirm();
        this.balance = this.balance.subtract(reservation.getAmount());
        this.updatedAt = ZonedDateTime.now();

        addDomainEvent(new BalanceConfirmedEvent(this, reservationId,
                reservation.getTransferId(), ZonedDateTime.now()));
        return reservation;
    }

    /**
     * Releases a pending reservation, making the reserved amount available again.
     *
     * @param reservationId the reservation to release
     * @return the modified reservation (now RELEASED) so callers can persist it
     * @throws AccountDomainException if reservation is not found or not pending
     */
    public BalanceReservation releaseReservation(ReservationId reservationId) {
        BalanceReservation reservation = findPendingReservation(reservationId);
        reservation.release();
        this.updatedAt = ZonedDateTime.now();

        addDomainEvent(new BalanceReleasedEvent(this, reservationId,
                reservation.getTransferId(), ZonedDateTime.now()));
        return reservation;
    }

    /**
     * Credits the account balance (e.g., for receiving a transfer).
     *
     * @param amount the amount to credit
     */
    public void creditBalance(Money amount) {
        this.balance = this.balance.add(amount);
        this.updatedAt = ZonedDateTime.now();
    }

    /**
     * Returns the available balance: current balance minus sum of all pending reservation amounts.
     */
    public Money getAvailableBalance() {
        Money pendingTotal = reservations.stream()
                .filter(BalanceReservation::isPending)
                .map(BalanceReservation::getAmount)
                .reduce(Money.ZERO, Money::add);
        return balance.subtract(pendingTotal);
    }

    private void validateAccount() {
        if (userId == null) {
            throw new AccountDomainException("Account userId is required");
        }
    }

    private BalanceReservation findPendingReservation(ReservationId reservationId) {
        return reservations.stream()
                .filter(r -> r.getId().equals(reservationId) && r.isPending())
                .findFirst()
                .orElseThrow(() -> new AccountDomainException(
                        "Pending reservation not found. Reservation id: "
                                + reservationId.getValue()));
    }

    public static final class Builder {
        private AccountId id;
        private UserId userId;
        private Money balance;
        private AccountStatus status;
        private ZonedDateTime createdAt;
        private ZonedDateTime updatedAt;
        private List<BalanceReservation> reservations;

        private Builder() {
        }

        public static Builder builder() {
            return new Builder();
        }

        public Builder id(AccountId val) {
            id = val;
            return this;
        }

        public Builder userId(UserId val) {
            userId = val;
            return this;
        }

        public Builder balance(Money val) {
            balance = val;
            return this;
        }

        public Builder status(AccountStatus val) {
            status = val;
            return this;
        }

        public Builder createdAt(ZonedDateTime val) {
            createdAt = val;
            return this;
        }

        public Builder updatedAt(ZonedDateTime val) {
            updatedAt = val;
            return this;
        }

        public Builder reservations(List<BalanceReservation> val) {
            reservations = val;
            return this;
        }

        public Account build() {
            return new Account(this);
        }
    }
}
