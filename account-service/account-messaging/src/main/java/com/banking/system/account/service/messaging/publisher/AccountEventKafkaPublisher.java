package com.banking.system.account.service.messaging.publisher;

import com.banking.system.account.service.application.service.config.AccountServiceConfigData;
import com.banking.system.account.service.application.service.outbox.model.AccountCreatedEventPayload;
import com.banking.system.account.service.application.service.outbox.model.AccountOutboxMessage;
import com.banking.system.account.service.application.service.outbox.model.BalanceConfirmationResponsePayload;
import com.banking.system.account.service.application.service.outbox.model.BalanceReservationResponsePayload;
import com.banking.system.account.service.application.service.port.output.message.AccountEventPublisher;
import com.banking.system.account.service.messaging.mapper.AccountMessagingDataMapper;
import com.banking.system.kafka.avro.model.AccountResponseAvroModel;
import com.banking.system.kafka.avro.model.BalanceConfirmationResponseAvroModel;
import com.banking.system.kafka.avro.model.BalanceReservationResponseAvroModel;
import com.banking.system.kafka.producer.KafkaMessageHelper;
import com.banking.system.kafka.producer.service.KafkaProducer;
import com.banking.system.outbox.model.OutboxStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.function.BiConsumer;

import static com.banking.system.saga.SagaConstants.AUTHORIZATION_SAGA_NAME;
import static com.banking.system.saga.SagaConstants.BALANCE_CONFIRMATION_RESPONSE;
import static com.banking.system.saga.SagaConstants.BALANCE_RESERVATION_RESPONSE;

/**
 * Single Kafka publisher that dispatches account-side outbox messages to the
 * appropriate topic based on the outbox message type.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AccountEventKafkaPublisher implements AccountEventPublisher {

    private final AccountServiceConfigData accountServiceConfigData;
    private final KafkaProducer<String, AccountResponseAvroModel> accountResponseProducer;
    private final KafkaProducer<String, BalanceReservationResponseAvroModel> reservationResponseProducer;
    private final KafkaProducer<String, BalanceConfirmationResponseAvroModel> confirmationResponseProducer;
    private final AccountMessagingDataMapper messagingDataMapper;
    private final KafkaMessageHelper kafkaMessageHelper;

    @Override
    public void publish(AccountOutboxMessage message,
                        BiConsumer<AccountOutboxMessage, OutboxStatus> callback) {
        String sagaId = message.getSagaId().toString();
        String type = message.getType();
        log.info("Publishing account outbox sagaId='{}' type='{}'", sagaId, type);

        try {
            if (AUTHORIZATION_SAGA_NAME.equals(type)) {
                publishAccountCreated(message, sagaId, callback);
            } else if (BALANCE_RESERVATION_RESPONSE.equals(type)) {
                publishReservationResponse(message, sagaId, callback);
            } else if (BALANCE_CONFIRMATION_RESPONSE.equals(type)) {
                publishConfirmationResponse(message, sagaId, callback);
            } else {
                log.warn("Unknown outbox message type '{}' — id={}", type, message.getId());
            }
        } catch (Exception e) {
            log.error("Unexpected error publishing account outbox sagaId='{}' type='{}': {}",
                    sagaId, type, e.getMessage(), e);
            callback.accept(message, OutboxStatus.FAILED);
        }
    }

    private void publishAccountCreated(AccountOutboxMessage message, String sagaId,
                                       BiConsumer<AccountOutboxMessage, OutboxStatus> callback) {
        String topic = accountServiceConfigData.getAccountResponseTopicName();
        AccountCreatedEventPayload payload = kafkaMessageHelper.getMessagePayload(
                message.getPayload(), AccountCreatedEventPayload.class);
        AccountResponseAvroModel avro = messagingDataMapper.accountCreatedEventPayloadToAccountResponseAvroModel(sagaId, payload);
        accountResponseProducer.send(topic, sagaId, avro,
                kafkaMessageHelper.getKafkaCallback(topic, avro, message, callback,
                        "AccountResponseAvroModel"));
    }

    private void publishReservationResponse(AccountOutboxMessage message, String sagaId,
                                            BiConsumer<AccountOutboxMessage, OutboxStatus> callback) {
        String topic = accountServiceConfigData.getBalanceReservationResponseTopicName();
        BalanceReservationResponsePayload payload = kafkaMessageHelper.getMessagePayload(
                message.getPayload(), BalanceReservationResponsePayload.class);
        BalanceReservationResponseAvroModel avro = messagingDataMapper.reservationResponsePayloadToAvroModel(sagaId, payload);
        reservationResponseProducer.send(topic, sagaId, avro,
                kafkaMessageHelper.getKafkaCallback(topic, avro, message, callback,
                        "BalanceReservationResponseAvroModel"));
    }

    private void publishConfirmationResponse(AccountOutboxMessage message, String sagaId,
                                             BiConsumer<AccountOutboxMessage, OutboxStatus> callback) {
        String topic = accountServiceConfigData.getBalanceConfirmationResponseTopicName();
        BalanceConfirmationResponsePayload payload = kafkaMessageHelper.getMessagePayload(
                message.getPayload(), BalanceConfirmationResponsePayload.class);
        BalanceConfirmationResponseAvroModel avro = messagingDataMapper.confirmationResponsePayloadToAvroModel(sagaId, payload);
        confirmationResponseProducer.send(topic, sagaId, avro,
                kafkaMessageHelper.getKafkaCallback(topic, avro, message, callback,
                        "BalanceConfirmationResponseAvroModel"));
    }
}
