package com.banking.system.authorization.service.application.service.helper;

import com.banking.system.authorization.service.application.service.mapper.AuthorizationDomainMapper;
import com.banking.system.authorization.service.application.service.outbox.model.AuthorizationCreatedEventPayload;
import com.banking.system.authorization.service.application.service.outbox.model.AuthorizationOutboxMessage;
import com.banking.system.authorization.service.application.service.port.output.repository.AuthorizationOutboxRepository;
import com.banking.system.authorization.service.domain.event.UserCreatedEvent;
import com.banking.system.outbox.model.OutboxStatus;
import com.banking.system.saga.SagaConstants;
import com.banking.system.saga.SagaStatus;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.ZonedDateTime;
import java.util.UUID;

/**
 * Helper that creates and persists outbox messages within an existing transaction.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AuthorizationOutboxHelper {

    private final AuthorizationOutboxRepository outboxRepository;
    private final AuthorizationDomainMapper     domainMapper;
    private final ObjectMapper                  objectMapper;

    /**
     * Saves a UserCreatedEvent as an outbox record.
     * Must be called within a @Transactional context (the same as the user save).
     */
    @Transactional
    public void saveUserCreatedOutboxMessage(UserCreatedEvent event, UUID sagaId) {
        AuthorizationCreatedEventPayload payload =
                domainMapper.userCreatedEventToPayload(event);

        String payloadJson = toJson(payload);

        AuthorizationOutboxMessage message = AuthorizationOutboxMessage.builder()
                .id(UUID.randomUUID())
                .sagaId(sagaId)
                .createdAt(ZonedDateTime.now())
                .type(SagaConstants.AUTHORIZATION_SAGA_NAME)
                .payload(payloadJson)
                .outboxStatus(OutboxStatus.STARTED)
                .sagaStatus(SagaStatus.STARTED)
                .version(0)
                .build();

        outboxRepository.save(message);
        log.info("Outbox message saved for sagaId='{}' type='{}'", sagaId, message.getType());
    }

    /**
     * Updates the outbox status of a message (called after Kafka publish attempt).
     */
    @Transactional
    public void updateOutboxStatus(AuthorizationOutboxMessage message, OutboxStatus status) {
        message.setOutboxStatus(status);
        message.setProcessedAt(ZonedDateTime.now());
        outboxRepository.save(message);
        log.info("Outbox message id='{}' updated to status='{}'", message.getId(), status);
    }

    private String toJson(Object object) {
        try {
            return objectMapper.writeValueAsString(object);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Could not serialize outbox payload", e);
        }
    }
}
