package com.banking.system.transfer.service.messaging.listener;

import com.banking.system.kafka.avro.model.BalanceConfirmationResponseAvroModel;
import com.banking.system.kafka.avro.model.BalanceConfirmationStatus;
import com.banking.system.kafka.consumer.service.KafkaConsumer;
import com.banking.system.transfer.service.application.service.dto.message.BalanceConfirmationResponse;
import com.banking.system.transfer.service.application.service.port.input.message.listener.BalanceConfirmationResponseMessageListener;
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
public class BalanceConfirmationResponseKafkaListener implements KafkaConsumer<BalanceConfirmationResponseAvroModel> {

    private final BalanceConfirmationResponseMessageListener balanceConfirmationResponseMessageListener;
    private final TransferMessagingMapper mapper;

    @Override
    @KafkaListener(
            id = "${kafka-consumer-config.balance-confirmation-response-group-id}",
            topics = "${transfer-service.balance-confirmation-response-topic-name}")
    public void receive(@Payload List<BalanceConfirmationResponseAvroModel> messages,
                        @Header(KafkaHeaders.RECEIVED_KEY) List<String> keys,
                        @Header(KafkaHeaders.RECEIVED_PARTITION) List<Integer> partitions,
                        @Header(KafkaHeaders.OFFSET) List<Long> offsets) {
        log.info("{} BalanceConfirmationResponse messages received with keys {} partitions {} offsets {}",
                messages.size(), keys, partitions, offsets);

        messages.forEach(avro -> {
            BalanceConfirmationResponse response = mapper.avroToConfirmationResponse(avro);
            if (avro.getStatus() == BalanceConfirmationStatus.SUCCESS) {
                balanceConfirmationResponseMessageListener.balanceConfirmed(response);
            } else {
                balanceConfirmationResponseMessageListener.balanceConfirmationFailed(response);
            }
        });
    }
}
