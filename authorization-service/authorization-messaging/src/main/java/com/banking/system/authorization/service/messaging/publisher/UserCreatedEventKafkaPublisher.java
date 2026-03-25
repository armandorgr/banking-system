package com.banking.system.authorization.service.messaging.publisher;

import com.banking.system.authorization.service.application.service.outbox.model.AuthorizationOutboxMessage;
import com.banking.system.authorization.service.application.service.port.output.repository.UserCreatedEventPublisher;
import com.banking.system.authorization.service.messaging.mapper.MessagingMapper;
import com.banking.system.kafka.avro.model.UserCreatedAvroModel;
import com.banking.system.kafka.producer.service.KafkaProducer;
import com.banking.system.outbox.model.OutboxStatus;
import com.banking.system.kafka.config.data.KafkaConfigData;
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

    private final KafkaProducer<String, UserCreatedAvroModel> kafkaProducer;
    private final KafkaConfigData kafkaConfigData;
    private final MessagingMapper                             messagingMapper;

    @Override
    public void publish(AuthorizationOutboxMessage outboxMessage,
                        BiConsumer<AuthorizationOutboxMessage, OutboxStatus> callback) {

        String sagaId  = outboxMessage.getSagaId().toString();
        String topic   = kafkaConfigData.getAuthorizationEventsTopicName();

        log.info("Publishing UserCreatedEvent for sagaId='{}' to topic='{}'", sagaId, topic);

        try {
            UserCreatedAvroModel avroModel =
                    messagingMapper.outboxMessageToAvroModel(outboxMessage);

            kafkaProducer.send(topic, sagaId, avroModel, (result, ex) -> {
                if (ex != null) {
                    log.error("Error publishing UserCreatedEvent for sagaId='{}': {}",
                            sagaId, ex.getMessage(), ex);
                    callback.accept(outboxMessage, OutboxStatus.FAILED);
                } else {
                    log.info("UserCreatedEvent published successfully for sagaId='{}'", sagaId);
                    callback.accept(outboxMessage, OutboxStatus.COMPLETED);
                }
            });

        } catch (Exception e) {
            log.error("Unexpected error publishing outbox message sagaId='{}': {}",
                    sagaId, e.getMessage(), e);
            callback.accept(outboxMessage, OutboxStatus.FAILED);
        }
    }
}
