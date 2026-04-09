package com.banking.system.authorization.service.application.service.helper;

import com.banking.system.authorization.service.application.service.mapper.AuthorizationDomainMapper;
import com.banking.system.authorization.service.application.service.outbox.model.AuthorizationCreatedEventPayload;
import com.banking.system.authorization.service.application.service.outbox.model.AuthorizationOutboxMessage;
import com.banking.system.authorization.service.application.service.port.output.repository.AuthorizationOutboxRepository;
import com.banking.system.authorization.service.domain.exception.AuthorizationDomainException;
import com.banking.system.outbox.model.OutboxStatus;
import com.banking.system.saga.SagaStatus;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.ZonedDateTime;
import java.util.Optional;
import java.util.UUID;

import static com.banking.system.saga.SagaConstants.AUTHORIZATION_SAGA_NAME;

/**
 * Helper that creates and persists outbox messages within an existing transaction.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AuthorizationOutboxHelper {

    private final AuthorizationOutboxRepository outboxRepository;
    private final AuthorizationDomainMapper domainMapper;
    private final ObjectMapper objectMapper;

    @Transactional(readOnly = true)
    public Optional<AuthorizationOutboxMessage> getAuthorizationOutboxMessageBySagaIdAndSagaStatus(UUID sagaId, SagaStatus... sagaStatus) {
        return outboxRepository.findByTypeAndSagaIdAndSagaStatus(AUTHORIZATION_SAGA_NAME, sagaId, sagaStatus);
    }


    /**
     * Saves a UserCreatedEvent as an outbox record.
     * Must be called within a @Transactional context (the same as the user save).
     */
    @Transactional
    public void saveUserCreatedOutboxMessage(AuthorizationCreatedEventPayload payload,
                                             SagaStatus sagaStatus,
                                             OutboxStatus outboxStatus,
                                             UUID sagaId) {

        AuthorizationOutboxMessage message = AuthorizationOutboxMessage.builder()
                .id(UUID.randomUUID())
                .sagaId(sagaId)
                .createdAt(ZonedDateTime.now())
                .type(AUTHORIZATION_SAGA_NAME)
                .payload(createPayload(payload))
                .outboxStatus(outboxStatus)
                .sagaStatus(sagaStatus)
                .version(0)
                .build();

        outboxRepository.save(message);
        log.info("Outbox message saved for sagaId='{}' type='{}'", sagaId, message.getType());
    }

    public void save(AuthorizationOutboxMessage message) {
        AuthorizationOutboxMessage response = outboxRepository.save(message);
        if (response == null) {
            log.error("Could not save AuthorizationOutboxMessage with Outbox id: {}", message.getId());
            throw new AuthorizationDomainException("\"Could not save AuthorizationOutboxMessage with Outbox id: {}" + message.getId());
        }
        log.info("Saved AuthorizationOutboxMessage with outbox id: {}", message.getId());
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

    private String createPayload(AuthorizationCreatedEventPayload payload) {
        try {
            return objectMapper.writeValueAsString(payload);
        } catch (JsonProcessingException e) {
            log.error("Could not create AuthorizationCreatedEventPayload for user id: {}",
                    payload.getUserId(), e);
            throw new AuthorizationDomainException("Could not create AuthorizationCreatedEventPayload for user id: " +
                    payload.getUserId(), e);
        }
    }
}
