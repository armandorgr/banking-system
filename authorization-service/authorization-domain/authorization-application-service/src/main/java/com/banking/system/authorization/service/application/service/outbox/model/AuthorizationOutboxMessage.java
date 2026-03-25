package com.banking.system.authorization.service.application.service.outbox.model;

import com.banking.system.outbox.model.OutboxStatus;
import com.banking.system.saga.SagaStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.ZonedDateTime;
import java.util.UUID;

/**
 * In-memory representation of an authorization outbox record.
 * Persisted by the dataaccess adapter; published by the messaging adapter.
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthorizationOutboxMessage {

    private UUID          id;
    private UUID          sagaId;
    private ZonedDateTime createdAt;
    private ZonedDateTime processedAt;
    private String        type;
    private String        payload;       // JSON-serialized event payload
    private OutboxStatus  outboxStatus;
    private SagaStatus    sagaStatus;
    private int           version;
}
