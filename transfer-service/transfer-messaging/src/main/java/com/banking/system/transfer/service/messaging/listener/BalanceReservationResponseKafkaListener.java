package com.banking.system.transfer.service.messaging.listener;

import com.banking.system.kafka.avro.model.BalanceReservationResponseAvroModel;
import com.banking.system.kafka.avro.model.BalanceReservationStatus;
import com.banking.system.kafka.consumer.service.KafkaConsumer;
import com.banking.system.transfer.service.application.service.dto.message.BalanceReservationResponse;
import com.banking.system.transfer.service.application.service.port.input.message.listener.BalanceResponseMessageListener;
import com.banking.system.transfer.service.messaging.mapper.TransferMessagingMapper;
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
public class BalanceReservationResponseKafkaListener implements KafkaConsumer<BalanceReservationResponseAvroModel> {

    private final BalanceResponseMessageListener balanceResponseMessageListener;
    private final TransferMessagingMapper mapper;

    @Override
    @KafkaListener(
            id = "${kafka-consumer-config.balance-reservation-response-group-id}",
            topics = "${transfer-service.balance-reservation-response-topic-name}")
    public void receive(@Payload List<BalanceReservationResponseAvroModel> messages,
                        @Header(KafkaHeaders.RECEIVED_KEY) List<String> keys,
                        @Header(KafkaHeaders.RECEIVED_PARTITION) List<Integer> partitions,
                        @Header(KafkaHeaders.OFFSET) List<Long> offsets) {
        log.info("{} BalanceReservationResponse messages received with keys {} partitions {} offsets {}",
                messages.size(), keys, partitions, offsets);

        messages.forEach(avro -> {
            BalanceReservationResponse response = mapper.avroToReservationResponse(avro);
            if (avro.getStatus() == BalanceReservationStatus.SUCCESS) {
                balanceResponseMessageListener.balanceReserved(response);
            } else {
                balanceResponseMessageListener.balanceReservationFailed(response);
            }
        });
    }
}
