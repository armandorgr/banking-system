package com.banking.system.account.service.application.service.port.output.message;

import com.banking.system.account.service.application.service.outbox.model.AccountOutboxMessage;
import com.banking.system.outbox.model.OutboxStatus;

import java.util.function.BiConsumer;

public interface AccountEventPublisher {

    void publish(AccountOutboxMessage message, BiConsumer<AccountOutboxMessage, OutboxStatus> callback);
}
