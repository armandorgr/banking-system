package com.banking.system.account.service.application.service.mapper;

import com.banking.system.account.service.application.service.dto.message.accountRequest;
import com.banking.system.account.service.application.service.dto.request.CreateAccountRequest;
import com.banking.system.account.service.application.service.dto.response.AccountResponse;
import com.banking.system.account.service.application.service.dto.response.BalanceReservedResponse;
import com.banking.system.account.service.application.service.dto.response.CreateAccountResponse;
import com.banking.system.account.service.application.service.outbox.model.AccountCreatedEventPayload;
import com.banking.system.account.service.domain.entity.Account;
import com.banking.system.account.service.domain.entity.BalanceReservation;
import com.banking.system.account.service.domain.event.AccountCreatedEvent;
import com.banking.system.account.service.domain.valueobject.AccountId;
import com.banking.system.account.service.domain.valueobject.AccountStatus;
import com.banking.system.account.service.domain.valueobject.Money;
import com.banking.system.common.domain.valueobject.UserId;
import org.mapstruct.Mapper;

import java.util.UUID;

@Mapper(componentModel = "spring")
public interface AccountDomainMapper {

    default Account createAccountRequestToAccount(CreateAccountRequest request) {
        return Account.Builder.builder()
                .id(AccountId.of(UUID.randomUUID()))
                .userId(UserId.of(request.getUserId()))
                .balance(Money.ZERO)
                .status(AccountStatus.ACTIVE)
                .build();
    }

    default Account userModelToUser(accountRequest userModel){
        return Account.Builder.builder()
                .id(AccountId.of(UUID.randomUUID()))
                .userId(UserId.of(UUID.fromString(userModel.getId())))
                .balance(Money.ZERO)
                .status(AccountStatus.ACTIVE)
                .build();
    }

    default CreateAccountResponse accountToCreateAccountResponse(Account account) {
        return CreateAccountResponse.builder()
                .accountId(account.getId().getValue())
                .balance(account.getBalance().getAmount())
                .build();
    }

    default AccountResponse accountToAccountResponse(Account account) {
        return AccountResponse.builder()
                .accountId(account.getId().getValue())
                .userId(account.getUserId().getValue())
                .balance(account.getBalance().getAmount())
                .status(account.getStatus().name())
                .build();
    }

    default BalanceReservedResponse toBalanceReservedResponse(BalanceReservation reservation) {
        return BalanceReservedResponse.builder()
                .reservationId(reservation.getId().getValue())
                .accountId(reservation.getAccountId().getValue())
                .amount(reservation.getAmount().getAmount())
                .transferId(reservation.getTransferId().getValue())
                .build();
    }

    default AccountCreatedEventPayload accountCreatedEventToPayload(AccountCreatedEvent event) {
        Account account = event.getAccount();
        return AccountCreatedEventPayload.builder()
                .accountId(account.getId().getValue().toString())
                .userId(account.getUserId().getValue().toString())
                .balance(account.getBalance().getAmount())
                .status(account.getStatus().name())
                .createdAt(event.getCreatedAt())
                .build();
    }
}
