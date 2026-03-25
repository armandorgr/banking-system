package com.banking.system.authorization.service.application.service.outbox.scheduler;

import com.banking.system.authorization.service.application.service.port.output.repository.AuthorizationOutboxRepository;
import com.banking.system.outbox.model.OutboxStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Scheduler that deletes processed (COMPLETED or FAILED) outbox messages.
 * Runs every 10 minutes to keep the outbox table lean.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AuthorizationOutboxCleanerScheduler {

    private final AuthorizationOutboxRepository outboxRepository;

    @Scheduled(fixedDelayString = "${authorization.outbox.cleaner.fixed-delay:600000}")
    public void cleanOutboxMessages() {
        log.info("Cleaning COMPLETED and FAILED outbox messages...");
        outboxRepository.deleteByOutboxStatus(OutboxStatus.COMPLETED);
        outboxRepository.deleteByOutboxStatus(OutboxStatus.FAILED);
        log.info("Outbox cleanup complete.");
    }
}
