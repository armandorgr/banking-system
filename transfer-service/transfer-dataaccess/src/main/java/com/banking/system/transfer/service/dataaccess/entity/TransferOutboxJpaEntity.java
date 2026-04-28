package com.banking.system.transfer.service.dataaccess.entity;

import com.banking.system.outbox.model.OutboxStatus;
import com.banking.system.saga.SagaStatus;
import jakarta.persistence.*;
import lombok.*;
import java.time.ZonedDateTime;
import java.util.UUID;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "transfer_outbox", schema = "transfer")
public class TransferOutboxJpaEntity {
    @Id
    @Column(columnDefinition = "uuid", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "saga_id", nullable = false, columnDefinition = "uuid")
    private UUID sagaId;

    @Column(name = "created_at", nullable = false, updatable = false)
    private ZonedDateTime createdAt;

    @Column(name = "processed_at")
    private ZonedDateTime processedAt;

    @Column(nullable = false, length = 100)
    private String type;

    @Column(nullable = false)
    private String payload;

    @Enumerated(EnumType.STRING)
    @Column(name = "outbox_status", nullable = false, length = 50)
    private OutboxStatus outboxStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "saga_status", nullable = false, length = 50)
    private SagaStatus sagaStatus;

    @Version
    @Column(nullable = false)
    private int version;
}
