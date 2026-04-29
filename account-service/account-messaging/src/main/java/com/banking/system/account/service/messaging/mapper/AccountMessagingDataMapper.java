package com.banking.system.account.service.messaging.mapper;

import com.banking.system.account.service.application.service.dto.message.accountRequest;
import com.banking.system.account.service.application.service.outbox.model.AccountCreatedEventPayload;
import com.banking.system.account.service.application.service.outbox.model.BalanceConfirmationResponsePayload;
import com.banking.system.account.service.application.service.outbox.model.BalanceReservationResponsePayload;
import com.banking.system.kafka.avro.model.AccountRequestAvroModel;
import com.banking.system.kafka.avro.model.AccountResponseAvroModel;
import com.banking.system.kafka.avro.model.BalanceConfirmationResponseAvroModel;
import com.banking.system.kafka.avro.model.BalanceConfirmationStatus;
import com.banking.system.kafka.avro.model.BalanceReservationResponseAvroModel;
import com.banking.system.kafka.avro.model.BalanceReservationStatus;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class AccountMessagingDataMapper {

    public accountRequest userCreatedAvroModelToUserModel(AccountRequestAvroModel accountRequestAvroModel) {
        return accountRequest.builder()
                .id(accountRequestAvroModel.getUserId())
                .firstName(accountRequestAvroModel.getFirstName())
                .lastname(accountRequestAvroModel.getLastName())
                .email(accountRequestAvroModel.getEmail())
                .sagaId(accountRequestAvroModel.getSagaId())
                .build();
    }

    public AccountResponseAvroModel accountCreatedEventPayloadToAccountResponseAvroModel(String sagaId,
                                                                                         AccountCreatedEventPayload accountCreatedEventPayload) {
        return AccountResponseAvroModel.newBuilder()
                .setSagaId(sagaId)
                .setAccountId(accountCreatedEventPayload.getAccountId())
                .setUserId(accountCreatedEventPayload.getUserId())
                .setCreatedAt(accountCreatedEventPayload.getCreatedAt().toInstant())
                .build();
    }

    public BalanceReservationResponseAvroModel reservationResponsePayloadToAvroModel(String sagaId,
                                                                                     BalanceReservationResponsePayload payload) {
        return BalanceReservationResponseAvroModel.newBuilder()
                .setSagaId(sagaId)
                .setTransferId(payload.getTransferId())
                .setReservationId(payload.getReservationId())
                .setAccountId(payload.getAccountId())
                .setAmount(payload.getAmount() != null ? payload.getAmount() : BigDecimal.ZERO)
                .setStatus(BalanceReservationStatus.valueOf(payload.getStatus()))
                .setReason(payload.getReason())
                .setCreatedAt(payload.getCreatedAt().toInstant())
                .build();
    }

    public BalanceConfirmationResponseAvroModel confirmationResponsePayloadToAvroModel(String sagaId,
                                                                                       BalanceConfirmationResponsePayload payload) {
        return BalanceConfirmationResponseAvroModel.newBuilder()
                .setSagaId(sagaId)
                .setTransferId(payload.getTransferId())
                .setAccountId(payload.getAccountId())
                .setReservationId(payload.getReservationId())
                .setStatus(BalanceConfirmationStatus.valueOf(payload.getStatus()))
                .setReason(payload.getReason())
                .setCreatedAt(payload.getCreatedAt().toInstant())
                .build();
    }
}
