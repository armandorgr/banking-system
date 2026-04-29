package com.banking.system.account.service.messaging.listener;

import com.banking.system.account.service.application.service.dto.message.BalanceReservationRequest;
import com.banking.system.account.service.application.service.port.input.message.listener.BalanceReservationRequestMessageListener;
import com.banking.system.kafka.avro.model.BalanceReservationRequestAvroModel;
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
public class BalanceReservationRequestKafkaListener implements KafkaConsumer<BalanceReservationRequestAvroModel> {

    private final BalanceReservationRequestMessageListener listener;

    @Override
    @KafkaListener(
            id = "${kafka-consumer-config.balance-reservation-request-group-id}",
            topics = "${account-service.balance-reservation-request-topic-name}")
    public void receive(@Payload List<BalanceReservationRequestAvroModel> messages,
                        @Header(KafkaHeaders.RECEIVED_KEY) List<String> keys,
                        @Header(KafkaHeaders.RECEIVED_PARTITION) List<Integer> partitions,
                        @Header(KafkaHeaders.OFFSET) List<Long> offsets) {
        log.info("{} BalanceReservationRequest messages received with keys {} partitions {} offsets {}",
                messages.size(), keys, partitions, offsets);

        messages.forEach(avro -> listener.reserveBalance(
                BalanceReservationRequest.builder()
                        .sagaId(avro.getSagaId())
                        .transferId(avro.getTransferId())
                        .fromAccountId(avro.getFromAccountId())
                        .toAccountId(avro.getToAccountId())
                        .amount(avro.getAmount())
                        .createdAt(avro.getCreatedAt())
                        .build()));
    }
}
