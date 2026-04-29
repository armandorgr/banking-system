package com.banking.system.transfer.service.application.service.port.output.message;

import com.banking.system.outbox.model.OutboxStatus;
import com.banking.system.transfer.service.application.service.outbox.model.TransferOutboxMessage;

import java.util.function.BiConsumer;

public interface TransferEventPublisher {
    void publish(TransferOutboxMessage message, BiConsumer<TransferOutboxMessage, OutboxStatus> callback);
}
