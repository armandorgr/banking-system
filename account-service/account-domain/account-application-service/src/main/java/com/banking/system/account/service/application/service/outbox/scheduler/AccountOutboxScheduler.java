package com.banking.system.account.service.application.service.outbox.scheduler;

import com.banking.system.account.service.application.service.outbox.model.AccountOutboxMessage;
import com.banking.system.account.service.application.service.port.output.message.AccountEventPublisher;
import com.banking.system.account.service.application.service.port.output.repository.AccountOutboxRepository;
import com.banking.system.outbox.model.OutboxStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class AccountOutboxScheduler {

    private final AccountOutboxRepository accountOutboxRepository;
    private final AccountEventPublisher accountEventPublisher;

    @Scheduled(fixedDelayString = "${account.outbox.scheduler.fixed-delay}",
            initialDelayString = "${account.outbox.scheduler.fixed-delay}")
    public void processOutboxMessages() {
        List<AccountOutboxMessage> messages =
                accountOutboxRepository.findByOutboxStatus(OutboxStatus.STARTED);

        if (!messages.isEmpty()) {
            log.info("Processing {} outbox messages", messages.size());
            messages.forEach(message ->
                    accountEventPublisher.publish(message, (outboxMessage, outboxStatus) -> {
                        outboxMessage.setOutboxStatus(outboxStatus);
                        accountOutboxRepository.save(outboxMessage);
                        log.info("AccountOutboxMessage updated with status: {} for id: {}",
                                outboxStatus, outboxMessage.getId());
                    }));
        }
    }
}
