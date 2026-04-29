package com.banking.system.transfer.service.messaging.publisher;

import com.banking.system.kafka.avro.model.BalanceConfirmationRequestAvroModel;
import com.banking.system.kafka.avro.model.BalanceReservationRequestAvroModel;
import com.banking.system.kafka.producer.KafkaMessageHelper;
import com.banking.system.kafka.producer.service.KafkaProducer;
import com.banking.system.outbox.model.OutboxStatus;
import com.banking.system.transfer.service.application.service.config.TransferServiceConfigData;
import com.banking.system.transfer.service.application.service.outbox.model.BalanceConfirmationRequestPayload;
import com.banking.system.transfer.service.application.service.outbox.model.BalanceReservationRequestPayload;
import com.banking.system.transfer.service.application.service.outbox.model.TransferOutboxMessage;
import com.banking.system.transfer.service.application.service.port.output.message.TransferEventPublisher;
import com.banking.system.transfer.service.messaging.mapper.TransferMessagingMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.function.BiConsumer;

import static com.banking.system.saga.SagaConstants.BALANCE_CONFIRMATION_REQUEST;
import static com.banking.system.saga.SagaConstants.BALANCE_RESERVATION_REQUEST;

/**
 * Publishes outbox messages produced by the Transfer saga.
 * Dispatches by message type so a single bean serves both request flows.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class TransferEventKafkaPublisher implements TransferEventPublisher {

    private final KafkaProducer<String, BalanceReservationRequestAvroModel> reservationRequestProducer;
    private final KafkaProducer<String, BalanceConfirmationRequestAvroModel> confirmationRequestProducer;
    private final TransferMessagingMapper mapper;
    private final TransferServiceConfigData configData;
    private final KafkaMessageHelper kafkaMessageHelper;

    @Override
    public void publish(TransferOutboxMessage message,
                        BiConsumer<TransferOutboxMessage, OutboxStatus> callback) {
        String type = message.getType();
        String sagaId = message.getSagaId().toString();
        try {
            if (BALANCE_RESERVATION_REQUEST.equals(type)) {
                publishReservationRequest(message, sagaId, callback);
            } else if (BALANCE_CONFIRMATION_REQUEST.equals(type)) {
                publishConfirmationRequest(message, sagaId, callback);
            } else {
                log.warn("Unknown outbox message type '{}' — id={}", type, message.getId());
            }
        } catch (Exception e) {
            log.error("Unexpected error publishing outbox message id={} type={}: {}",
                    message.getId(), type, e.getMessage(), e);
            callback.accept(message, OutboxStatus.FAILED);
        }
    }

    private void publishReservationRequest(TransferOutboxMessage message, String sagaId,
                                           BiConsumer<TransferOutboxMessage, OutboxStatus> callback) {
        String topic = configData.getBalanceReservationRequestTopicName();
        log.info("Publishing BalanceReservationRequest sagaId={} topic={}", sagaId, topic);

        BalanceReservationRequestPayload payload = kafkaMessageHelper.getMessagePayload(
                message.getPayload(), BalanceReservationRequestPayload.class);
        BalanceReservationRequestAvroModel avro = mapper.reservationPayloadToAvro(sagaId, payload);

        reservationRequestProducer.send(topic, sagaId, avro,
                kafkaMessageHelper.getKafkaCallback(topic, avro, message, callback,
                        "BalanceReservationRequestAvroModel"));
    }

    private void publishConfirmationRequest(TransferOutboxMessage message, String sagaId,
                                            BiConsumer<TransferOutboxMessage, OutboxStatus> callback) {
        String topic = configData.getBalanceConfirmationRequestTopicName();
        log.info("Publishing BalanceConfirmationRequest sagaId={} topic={}", sagaId, topic);

        BalanceConfirmationRequestPayload payload = kafkaMessageHelper.getMessagePayload(
                message.getPayload(), BalanceConfirmationRequestPayload.class);
        BalanceConfirmationRequestAvroModel avro = mapper.confirmationPayloadToAvro(sagaId, payload);

        confirmationRequestProducer.send(topic, sagaId, avro,
                kafkaMessageHelper.getKafkaCallback(topic, avro, message, callback,
                        "BalanceConfirmationRequestAvroModel"));
    }
}
