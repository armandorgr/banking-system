package com.banking.system.authorization.service.messaging.publisher;

import com.banking.system.authorization.service.application.service.config.AuthorizationServiceConfigData;
import com.banking.system.authorization.service.application.service.outbox.model.AuthorizationCreatedEventPayload;
import com.banking.system.authorization.service.application.service.outbox.model.AuthorizationOutboxMessage;
import com.banking.system.authorization.service.application.service.port.output.repository.UserCreatedEventPublisher;
import com.banking.system.authorization.service.messaging.mapper.MessagingMapper;
import com.banking.system.kafka.avro.model.AccountRequestAvroModel;
import com.banking.system.kafka.producer.KafkaMessageHelper;
import com.banking.system.kafka.producer.service.KafkaProducer;
import com.banking.system.outbox.model.OutboxStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.function.BiConsumer;

/**
 * Implements the UserCreatedEventPublisher output port using Kafka.
 * Serializes the outbox payload to an Avro model and sends it to the topic.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class UserCreatedEventKafkaPublisher implements UserCreatedEventPublisher {

    private final KafkaProducer<String, AccountRequestAvroModel> kafkaProducer;
    private final MessagingMapper messagingMapper;
    private final AuthorizationServiceConfigData authorizationServiceConfigData;
    private final KafkaMessageHelper kafkaMessageHelper;

    @Override
    public void publish(AuthorizationOutboxMessage outboxMessage,
                        BiConsumer<AuthorizationOutboxMessage, OutboxStatus> callback) {

        String sagaId = outboxMessage.getSagaId().toString();
        String topic = authorizationServiceConfigData.getAccountRequestTopicName();

        log.info("Publishing UserCreatedEvent for sagaId='{}' to topic='{}'", sagaId, topic);

        try {
            AuthorizationCreatedEventPayload payload = kafkaMessageHelper.getMessagePayload(outboxMessage.getPayload(), AuthorizationCreatedEventPayload.class);
            AccountRequestAvroModel avroModel = messagingMapper.outboxMessageToAvroModel(sagaId, payload);

            kafkaProducer.send(topic, sagaId, avroModel,kafkaMessageHelper.getKafkaCallback(
                    topic,
                    avroModel,
                    outboxMessage,
                    callback,
                    "AccountRequestAvroModel"
            ));

        } catch (Exception e) {
            log.error("Unexpected error publishing outbox message sagaId='{}': {}",
                    sagaId, e.getMessage(), e);
            callback.accept(outboxMessage, OutboxStatus.FAILED);
        }
    }
}
