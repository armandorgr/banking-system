package com.banking.system.transfer.service.application.service.outbox.scheduler;

import com.banking.system.outbox.model.OutboxStatus;
import com.banking.system.outbox.scheduler.OutboxScheduler;
import com.banking.system.transfer.service.application.service.helper.TransferOutboxHelper;
import com.banking.system.transfer.service.application.service.outbox.model.TransferOutboxMessage;
import com.banking.system.transfer.service.application.service.port.output.message.TransferEventPublisher;
import com.banking.system.transfer.service.application.service.port.output.repository.TransferOutboxRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class TransferOutboxScheduler implements OutboxScheduler {

    private final TransferOutboxRepository outboxRepository;
    private final TransferEventPublisher publisher;
    private final TransferOutboxHelper outboxHelper;

    @Override
    @Scheduled(fixedDelayString = "${transfer.outbox.scheduler.fixed-delay:2000}")
    public void processOutboxMessages() {
        List<TransferOutboxMessage> messages = outboxRepository.findByOutboxStatus(OutboxStatus.STARTED);
        if (messages.isEmpty()) {
            return;
        }
        log.info("Found {} TransferOutbox messages with status STARTED — publishing...", messages.size());
        messages.forEach(message ->
                publisher.publish(message, outboxHelper::updateOutboxStatus));
    }
}
