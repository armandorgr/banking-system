package com.banking.system.account.service.messaging.publisher;

import com.banking.system.account.service.application.service.config.AccountServiceConfigData;
import com.banking.system.account.service.application.service.outbox.model.AccountCreatedEventPayload;
import com.banking.system.account.service.application.service.outbox.model.AccountOutboxMessage;
import com.banking.system.account.service.application.service.port.output.message.AccountEventPublisher;
import com.banking.system.account.service.messaging.mapper.AccountMessagingDataMapper;
import com.banking.system.kafka.avro.model.AccountResponseAvroModel;
import com.banking.system.kafka.config.data.KafkaConfigData;
import com.banking.system.kafka.producer.KafkaMessageHelper;
import com.banking.system.kafka.producer.service.KafkaProducer;
import com.banking.system.outbox.model.OutboxStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.function.BiConsumer;

@Slf4j
@Component
@RequiredArgsConstructor
public class AccountEventKafkaPublisher implements AccountEventPublisher {

    private final AccountServiceConfigData accountServiceConfigData;
    private final KafkaProducer<String, AccountResponseAvroModel> kafkaProducer;
    private final AccountMessagingDataMapper messagingDataMapper;
    private final KafkaMessageHelper kafkaMessageHelper;

    @Override
    public void publish(AccountOutboxMessage message,
                        BiConsumer<AccountOutboxMessage, OutboxStatus> callback) {
        String sagaId = message.getSagaId().toString();
        String topicName = accountServiceConfigData.getAccountResponseTopicName();
        log.info("Publishing account event for sagaId='{}', type='{}'", sagaId, message.getType());

        try {
            AccountCreatedEventPayload payload = kafkaMessageHelper.getMessagePayload(message.getPayload(), AccountCreatedEventPayload.class);
            AccountResponseAvroModel responseAvroModel = messagingDataMapper.accountCreatedEventPayloadToAccountResponseAvroModel(sagaId, payload);

            kafkaProducer.send(topicName, sagaId, responseAvroModel, kafkaMessageHelper.getKafkaCallback(
                    topicName,
                    responseAvroModel,
                    message,
                    callback,
                    "AccountResponseAvroModel"
            ));
        } catch (Exception e) {
            log.error("Unexpected error publishing outbox message sagaId='{}': {}",
                    sagaId, e.getMessage(), e);
            callback.accept(message, OutboxStatus.FAILED);
        }
    }
}
