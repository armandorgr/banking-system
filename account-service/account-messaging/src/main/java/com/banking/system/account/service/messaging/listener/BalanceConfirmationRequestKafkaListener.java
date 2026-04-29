package com.banking.system.account.service.messaging.listener;

import com.banking.system.account.service.application.service.dto.message.BalanceConfirmationRequest;
import com.banking.system.account.service.application.service.port.input.message.listener.BalanceConfirmationRequestMessageListener;
import com.banking.system.kafka.avro.model.BalanceConfirmationRequestAvroModel;
import com.banking.system.kafka.consumer.service.KafkaConsumer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class BalanceConfirmationRequestKafkaListener implements KafkaConsumer<BalanceConfirmationRequestAvroModel> {

    private final BalanceConfirmationRequestMessageListener listener;

    @Override
    @KafkaListener(
            id = "${kafka-consumer-config.balance-confirmation-request-group-id}",
            topics = "${account-service.balance-confirmation-request-topic-name}")
    public void receive(@Payload List<BalanceConfirmationRequestAvroModel> messages,
                        @Header(KafkaHeaders.RECEIVED_KEY) List<String> keys,
                        @Header(KafkaHeaders.RECEIVED_PARTITION) List<Integer> partitions,
                        @Header(KafkaHeaders.OFFSET) List<Long> offsets) {
        log.info("{} BalanceConfirmationRequest messages received with keys {} partitions {} offsets {}",
                messages.size(), keys, partitions, offsets);

        messages.forEach(avro -> listener.confirmReservation(
                BalanceConfirmationRequest.builder()
                        .sagaId(avro.getSagaId())
                        .transferId(avro.getTransferId())
                        .accountId(avro.getAccountId())
                        .reservationId(avro.getReservationId())
                        .createdAt(avro.getCreatedAt())
                        .build()));
    }
}
