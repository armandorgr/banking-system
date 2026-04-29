package com.banking.system.account.service.application.service.helper;

import com.banking.system.account.service.application.service.outbox.model.AccountCreatedEventPayload;
import com.banking.system.account.service.application.service.outbox.model.AccountOutboxMessage;
import com.banking.system.account.service.application.service.outbox.model.BalanceConfirmationResponsePayload;
import com.banking.system.account.service.application.service.outbox.model.BalanceReservationResponsePayload;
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
import static com.banking.system.saga.SagaConstants.BALANCE_CONFIRMATION_RESPONSE;
import static com.banking.system.saga.SagaConstants.BALANCE_RESERVATION_RESPONSE;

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
        save(buildOutboxMessage(serialize(payload), AUTHORIZATION_SAGA_NAME,
                sagaId, sagaStatus, outboxStatus));
    }

    @Transactional
    public void saveBalanceReservationResponseOutboxMessage(BalanceReservationResponsePayload payload,
                                                            UUID sagaId,
                                                            SagaStatus sagaStatus,
                                                            OutboxStatus outboxStatus) {
        save(buildOutboxMessage(serialize(payload), BALANCE_RESERVATION_RESPONSE,
                sagaId, sagaStatus, outboxStatus));
    }

    @Transactional
    public void saveBalanceConfirmationResponseOutboxMessage(BalanceConfirmationResponsePayload payload,
                                                             UUID sagaId,
                                                             SagaStatus sagaStatus,
                                                             OutboxStatus outboxStatus) {
        save(buildOutboxMessage(serialize(payload), BALANCE_CONFIRMATION_RESPONSE,
                sagaId, sagaStatus, outboxStatus));
    }

    @Transactional
    public void updateOutboxStatus(AccountOutboxMessage message, OutboxStatus status) {
        message.setOutboxStatus(status);
        message.setProcessedAt(ZonedDateTime.now(ZoneId.of("UTC")));
        accountOutboxRepository.save(message);
        log.info("AccountOutboxMessage id={} status updated to {}", message.getId(), status);
    }

    private AccountOutboxMessage buildOutboxMessage(String payloadJson,
                                                    String type,
                                                    UUID sagaId,
                                                    SagaStatus sagaStatus,
                                                    OutboxStatus outboxStatus) {
        return AccountOutboxMessage.builder()
                .id(UUID.randomUUID())
                .sagaId(sagaId)
                .createdAt(ZonedDateTime.now(ZoneId.of("UTC")))
                .type(type)
                .payload(payloadJson)
                .outboxStatus(outboxStatus)
                .sagaStatus(sagaStatus)
                .version(0)
                .build();
    }

    private void save(AccountOutboxMessage outboxMessage) {
        accountOutboxRepository.save(outboxMessage);
        log.info("AccountOutboxMessage saved id={} sagaId={} type={}",
                outboxMessage.getId(), outboxMessage.getSagaId(), outboxMessage.getType());
    }

    private String serialize(Object payload) {
        try {
            return objectMapper.writeValueAsString(payload);
        } catch (JsonProcessingException e) {
            log.error("Failed to serialize {}", payload.getClass().getSimpleName(), e);
            throw new RuntimeException("Failed to serialize " + payload.getClass().getSimpleName(), e);
        }
    }
}
