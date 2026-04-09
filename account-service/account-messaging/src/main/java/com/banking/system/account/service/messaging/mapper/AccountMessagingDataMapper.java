package com.banking.system.account.service.messaging.mapper;

import com.banking.system.account.service.application.service.dto.message.accountRequest;
import com.banking.system.account.service.application.service.outbox.model.AccountCreatedEventPayload;
import com.banking.system.kafka.avro.model.AccountRequestAvroModel;
import com.banking.system.kafka.avro.model.AccountResponseAvroModel;
import org.springframework.stereotype.Component;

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

    public AccountResponseAvroModel accountCreatedEventPayloadToAccountResponseAvroModel(String sagaId, AccountCreatedEventPayload accountCreatedEventPayload){
        return AccountResponseAvroModel.newBuilder()
                .setSagaId(sagaId)
                .setAccountId(accountCreatedEventPayload.getAccountId())
                .setUserId(accountCreatedEventPayload.getUserId())
                .setCreatedAt(accountCreatedEventPayload.getCreatedAt().toInstant())
                .build();
    }
}
