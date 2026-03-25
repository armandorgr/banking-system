package com.banking.system.authorization.service.application.service.outbox.scheduler;

import com.banking.system.authorization.service.application.service.helper.AuthorizationOutboxHelper;
import com.banking.system.authorization.service.application.service.outbox.model.AuthorizationOutboxMessage;
import com.banking.system.authorization.service.application.service.port.output.repository.AuthorizationOutboxRepository;
import com.banking.system.authorization.service.application.service.port.output.repository.UserCreatedEventPublisher;
import com.banking.system.outbox.model.OutboxStatus;
import com.banking.system.outbox.scheduler.OutboxScheduler;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Scheduler that reads STARTED outbox messages and publishes them to Kafka.
 * Runs every 2 seconds. On success marks COMPLETED; on failure marks FAILED.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AuthorizationOutboxScheduler implements OutboxScheduler {

    private final AuthorizationOutboxRepository outboxRepository;
    private final UserCreatedEventPublisher      publisher;
    private final AuthorizationOutboxHelper      outboxHelper;

    @Override
    @Scheduled(fixedDelayString = "${authorization.outbox.scheduler.fixed-delay:2000}")
    public void processOutboxMessages() {
        List<AuthorizationOutboxMessage> messages =
                outboxRepository.findByOutboxStatus(OutboxStatus.STARTED);

        if (messages.isEmpty()) {
            return;
        }

        log.info("Found {} outbox message(s) with status STARTED — publishing...",
                messages.size());

        messages.forEach(message ->
                publisher.publish(message, (msg, newStatus) ->
                        outboxHelper.updateOutboxStatus(msg, newStatus))
        );
    }
}
