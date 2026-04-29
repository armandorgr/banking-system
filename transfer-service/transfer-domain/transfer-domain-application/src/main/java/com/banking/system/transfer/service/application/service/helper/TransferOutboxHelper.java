package com.banking.system.transfer.service.application.service.helper;

import com.banking.system.outbox.model.OutboxStatus;
import com.banking.system.saga.SagaStatus;
import com.banking.system.transfer.service.application.service.outbox.model.BalanceConfirmationRequestPayload;
import com.banking.system.transfer.service.application.service.outbox.model.BalanceReservationRequestPayload;
import com.banking.system.transfer.service.application.service.outbox.model.TransferOutboxMessage;
import com.banking.system.transfer.service.application.service.port.output.repository.TransferOutboxRepository;
import com.banking.system.transfer.service.domain.exception.TransferDomainException;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.UUID;

import static com.banking.system.saga.SagaConstants.BALANCE_CONFIRMATION_REQUEST;
import static com.banking.system.saga.SagaConstants.BALANCE_RESERVATION_REQUEST;

/**
 * Persists outbox messages produced by the Transfer saga (request side).
 * Must be invoked inside the same @Transactional scope that mutates the Transfer
 * aggregate so DB write and outbox insert commit atomically.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class TransferOutboxHelper {

    private final TransferOutboxRepository outboxRepository;
    private final ObjectMapper objectMapper;

    @Transactional
    public void saveBalanceReservationRequestOutboxMessage(BalanceReservationRequestPayload payload,
                                                           UUID sagaId,
                                                           SagaStatus sagaStatus,
                                                           OutboxStatus outboxStatus) {
        TransferOutboxMessage message = TransferOutboxMessage.builder()
                .id(UUID.randomUUID())
                .sagaId(sagaId)
                .createdAt(ZonedDateTime.now(ZoneId.of("UTC")))
                .type(BALANCE_RESERVATION_REQUEST)
                .payload(serialize(payload))
                .outboxStatus(outboxStatus)
                .sagaStatus(sagaStatus)
                .version(0)
                .build();
        outboxRepository.save(message);
        log.info("BalanceReservationRequest outbox saved with id: {} sagaId: {}", message.getId(), sagaId);
    }

    @Transactional
    public void saveBalanceConfirmationRequestOutboxMessage(BalanceConfirmationRequestPayload payload,
                                                            UUID sagaId,
                                                            SagaStatus sagaStatus,
                                                            OutboxStatus outboxStatus) {
        TransferOutboxMessage message = TransferOutboxMessage.builder()
                .id(UUID.randomUUID())
                .sagaId(sagaId)
                .createdAt(ZonedDateTime.now(ZoneId.of("UTC")))
                .type(BALANCE_CONFIRMATION_REQUEST)
                .payload(serialize(payload))
                .outboxStatus(outboxStatus)
                .sagaStatus(sagaStatus)
                .version(0)
                .build();
        outboxRepository.save(message);
        log.info("BalanceConfirmationRequest outbox saved with id: {} sagaId: {}", message.getId(), sagaId);
    }

    @Transactional
    public void updateOutboxStatus(TransferOutboxMessage message, OutboxStatus status) {
        message.setOutboxStatus(status);
        message.setProcessedAt(ZonedDateTime.now(ZoneId.of("UTC")));
        outboxRepository.save(message);
        log.info("TransferOutboxMessage id={} status updated to {}", message.getId(), status);
    }

    private String serialize(Object payload) {
        try {
            return objectMapper.writeValueAsString(payload);
        } catch (JsonProcessingException e) {
            log.error("Could not serialize payload {}", payload.getClass().getSimpleName(), e);
            throw new TransferDomainException("Could not serialize outbox payload " + payload.getClass().getSimpleName(), e);
        }
    }
}
