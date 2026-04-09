package com.banking.system.account.service.application.service.outbox.scheduler;

import com.banking.system.account.service.application.service.port.output.repository.AccountOutboxRepository;
import com.banking.system.outbox.model.OutboxStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class AccountOutboxCleanerScheduler {

    private final AccountOutboxRepository accountOutboxRepository;

    @Scheduled(fixedDelayString = "${account.outbox.cleaner.fixed-delay}",
            initialDelayString = "${account.outbox.cleaner.fixed-delay}")
    public void cleanOutboxMessages() {
        log.info("Cleaning completed outbox messages");
        accountOutboxRepository.deleteByOutboxStatus(OutboxStatus.COMPLETED);
        log.info("Completed outbox messages cleaned");
    }
}
