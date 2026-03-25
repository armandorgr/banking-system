package com.banking.system.authorization.service.messaging.mapper;

import com.banking.system.authorization.service.application.service.outbox.model.AuthorizationCreatedEventPayload;
import com.banking.system.authorization.service.application.service.outbox.model.AuthorizationOutboxMessage;
import com.banking.system.kafka.avro.model.UserCreatedAvroModel;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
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
    @SneakyThrows
    public UserCreatedAvroModel outboxMessageToAvroModel(AuthorizationOutboxMessage message) {
        AuthorizationCreatedEventPayload payload = objectMapper.readValue(
                message.getPayload(), AuthorizationCreatedEventPayload.class);

        return UserCreatedAvroModel.newBuilder()
                .setSagaId(message.getSagaId().toString())
                .setUserId(payload.getUserId())
                .setEmail(payload.getEmail())
                .setFirstName(payload.getFirstName())
                .setLastName(payload.getLastName())
                .setRole(payload.getRole())
                .setCreatedAt(payload.getCreatedAt().toInstant())
                .build();
    }
}
