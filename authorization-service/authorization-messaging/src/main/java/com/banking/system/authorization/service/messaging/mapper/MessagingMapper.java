package com.banking.system.authorization.service.messaging.mapper;

import com.banking.system.authorization.service.application.service.dto.response.AccountResponse;
import com.banking.system.authorization.service.application.service.outbox.model.AuthorizationCreatedEventPayload;
import com.banking.system.kafka.avro.model.AccountRequestAvroModel;
import com.banking.system.kafka.avro.model.AccountResponseAvroModel;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * Converts outbox payloads to Avro models for Kafka publication.
 */
@Component
@RequiredArgsConstructor
public class MessagingMapper {

    private final ObjectMapper objectMapper;

    /**
     * Deserializes the JSON payload from the outbox message and maps it to an Avro model.
     */
    public AccountRequestAvroModel outboxMessageToAvroModel(String sagaId, AuthorizationCreatedEventPayload payload) {
        return AccountRequestAvroModel.newBuilder()
                .setSagaId(sagaId)
                .setUserId(payload.getUserId())
                .setEmail(payload.getEmail())
                .setFirstName(payload.getFirstName())
                .setLastName(payload.getLastName())
                .setRole(payload.getRole())
                .setCreatedAt(payload.getCreatedAt().toInstant())
                .build();
    }

    public AccountResponse accountResponseAvroModelToAccountResponse(AccountResponseAvroModel accountResponseAvroModel) {
        return AccountResponse.builder()
                .accountId(accountResponseAvroModel.getAccountId())
                .userId(accountResponseAvroModel.getUserId())
                .sagaId(accountResponseAvroModel.getSagaId())
                .createdAt(accountResponseAvroModel.getCreatedAt())
                .build();
    }
}
