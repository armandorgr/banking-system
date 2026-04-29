package com.banking.system.account.service.dataaccess.mapper;

import com.banking.system.account.service.application.service.outbox.model.AccountOutboxMessage;
import com.banking.system.account.service.dataaccess.entity.AccountJpaEntity;
import com.banking.system.account.service.dataaccess.entity.AccountOutboxJpaEntity;
import com.banking.system.account.service.dataaccess.entity.BalanceReservationJpaEntity;
import com.banking.system.account.service.domain.entity.Account;
import com.banking.system.account.service.domain.entity.BalanceReservation;
import com.banking.system.account.service.domain.valueobject.AccountId;
import com.banking.system.account.service.domain.valueobject.AccountStatus;
import com.banking.system.common.domain.valueobject.Money;
import com.banking.system.account.service.domain.valueobject.ReservationId;
import com.banking.system.account.service.domain.valueobject.ReservationStatus;
import com.banking.system.account.service.domain.valueobject.TransferId;
import com.banking.system.common.domain.valueobject.UserId;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface DataAccessMapper {

    // ── Account ─────────────────────────────────────────────────────────────

    default AccountJpaEntity accountToJpa(Account account) {
        return AccountJpaEntity.builder()
                .id(account.getId().getValue())
                .userId(account.getUserId().getValue())
                .balance(account.getBalance().getAmount())
                .status(account.getStatus().name())
                .createdAt(account.getCreatedAt())
                .updatedAt(account.getUpdatedAt())
                .build();
    }

    default Account jpaToAccount(AccountJpaEntity jpa) {
        return jpaToAccount(jpa, List.of());
    }

    default Account jpaToAccount(AccountJpaEntity jpa, List<BalanceReservation> reservations) {
        return Account.Builder.builder()
                .id(AccountId.of(jpa.getId()))
                .userId(UserId.of(jpa.getUserId()))
                .balance(Money.of(jpa.getBalance()))
                .status(AccountStatus.valueOf(jpa.getStatus()))
                .createdAt(jpa.getCreatedAt())
                .updatedAt(jpa.getUpdatedAt())
                .reservations(new java.util.ArrayList<>(reservations))
                .build();
    }

    // ── BalanceReservation ──────────────────────────────────────────────────

    default BalanceReservationJpaEntity reservationToJpa(BalanceReservation reservation) {
        return BalanceReservationJpaEntity.builder()
                .id(reservation.getId().getValue())
                .accountId(reservation.getAccountId().getValue())
                .transferId(reservation.getTransferId().getValue())
                .amount(reservation.getAmount().getAmount())
                .status(reservation.getStatus().name())
                .createdAt(reservation.getCreatedAt())
                .build();
    }

    default BalanceReservation jpaToReservation(BalanceReservationJpaEntity jpa) {
        return BalanceReservation.Builder.builder()
                .id(ReservationId.of(jpa.getId()))
                .accountId(AccountId.of(jpa.getAccountId()))
                .transferId(TransferId.of(jpa.getTransferId()))
                .amount(Money.of(jpa.getAmount()))
                .status(ReservationStatus.valueOf(jpa.getStatus()))
                .createdAt(jpa.getCreatedAt())
                .build();
    }

    // ── AccountOutboxMessage ────────────────────────────────────────────────

    default AccountOutboxJpaEntity outboxMessageToJpa(AccountOutboxMessage msg) {
        return AccountOutboxJpaEntity.builder()
                .id(msg.getId())
                .sagaId(msg.getSagaId())
                .createdAt(msg.getCreatedAt())
                .processedAt(msg.getProcessedAt())
                .type(msg.getType())
                .payload(msg.getPayload())
                .outboxStatus(msg.getOutboxStatus())
                .sagaStatus(msg.getSagaStatus())
                .version(msg.getVersion())
                .build();
    }

    default AccountOutboxMessage jpaToOutboxMessage(AccountOutboxJpaEntity jpa) {
        return AccountOutboxMessage.builder()
                .id(jpa.getId())
                .sagaId(jpa.getSagaId())
                .createdAt(jpa.getCreatedAt())
                .processedAt(jpa.getProcessedAt())
                .type(jpa.getType())
                .payload(jpa.getPayload())
                .outboxStatus(jpa.getOutboxStatus())
                .sagaStatus(jpa.getSagaStatus())
                .version(jpa.getVersion())
                .build();
    }
}
