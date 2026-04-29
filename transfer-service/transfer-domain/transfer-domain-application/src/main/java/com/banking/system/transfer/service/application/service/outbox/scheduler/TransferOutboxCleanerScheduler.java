package com.banking.system.transfer.service.application.service.outbox.scheduler;

import com.banking.system.outbox.model.OutboxStatus;
import com.banking.system.transfer.service.application.service.port.output.repository.TransferOutboxRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class TransferOutboxCleanerScheduler {

    private final TransferOutboxRepository outboxRepository;

    @Scheduled(fixedDelayString = "${transfer.outbox.cleaner.fixed-delay:600000}")
    public void cleanOutboxMessages() {
        log.info("Cleaning COMPLETED and FAILED transfer outbox messages...");
        outboxRepository.deleteByOutboxStatus(OutboxStatus.COMPLETED);
        outboxRepository.deleteByOutboxStatus(OutboxStatus.FAILED);
        log.info("Transfer outbox cleanup complete.");
    }
}
