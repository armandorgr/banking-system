package com.banking.system.transfer.service.application.service.outbox.model;

import com.banking.system.outbox.model.OutboxStatus;
import com.banking.system.saga.SagaStatus;
import lombok.*;

import java.time.ZonedDateTime;
import java.util.UUID;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TransferOutboxMessage {
    private UUID id;
    private UUID sagaId;
    private ZonedDateTime createdAt;
    private ZonedDateTime processedAt;
    private String type;
    private String payload;       // JSON-serialized event payload
    private OutboxStatus outboxStatus;
    private SagaStatus sagaStatus;
    private int version;
}
