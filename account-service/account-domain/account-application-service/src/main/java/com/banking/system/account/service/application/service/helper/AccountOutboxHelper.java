package com.banking.system.account.service.application.service.helper;

import com.banking.system.account.service.application.service.outbox.model.AccountCreatedEventPayload;
import com.banking.system.account.service.application.service.outbox.model.AccountOutboxMessage;
import com.banking.system.account.service.application.service.port.output.repository.AccountOutboxRepository;
import com.banking.system.account.service.domain.event.AccountCreatedEvent;
import com.banking.system.outbox.model.OutboxStatus;
import com.banking.system.saga.SagaStatus;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.UUID;

import static com.banking.system.saga.SagaConstants.AUTHORIZATION_SAGA_NAME;

@Slf4j
@Component
@RequiredArgsConstructor
public class AccountOutboxHelper {

    private final AccountOutboxRepository accountOutboxRepository;
    private final ObjectMapper objectMapper;

    @Transactional
    public void saveAccountCreatedOutboxMessage(AccountCreatedEvent event,
                                                AccountCreatedEventPayload payload,
                                                UUID sagaId,
                                                SagaStatus sagaStatus,
                                                OutboxStatus outboxStatus) {
        AccountOutboxMessage outboxMessage = AccountOutboxMessage.builder()
                .id(UUID.randomUUID())
                .sagaId(sagaId)
                .createdAt(ZonedDateTime.now(ZoneId.of("UTC")))
                .type(AUTHORIZATION_SAGA_NAME)
                .payload(serializePayload(payload))
                .outboxStatus(outboxStatus)
                .sagaStatus(sagaStatus)
                .version(0)
                .build();

        accountOutboxRepository.save(outboxMessage);
        log.info("AccountOutboxMessage saved with id: {} for saga: {}", outboxMessage.getId(), sagaId);
    }

    private String serializePayload(AccountCreatedEventPayload payload) {
        try {
            return objectMapper.writeValueAsString(payload);
        } catch (JsonProcessingException e) {
            log.error("Failed to serialize AccountCreatedEventPayload", e);
            throw new RuntimeException("Failed to serialize AccountCreatedEventPayload", e);
        }
    }
}
