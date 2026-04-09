package com.banking.system.authorization.service.messaging.listener;

import com.banking.system.authorization.service.application.service.port.input.message.listener.AccountResponseMessageListener;
import com.banking.system.authorization.service.messaging.mapper.MessagingMapper;
import com.banking.system.kafka.avro.model.AccountResponseAvroModel;
import com.banking.system.kafka.consumer.service.KafkaConsumer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
public class AccountKafkaListener implements KafkaConsumer<AccountResponseAvroModel> {

    private final AccountResponseMessageListener accountResponseMessageListener;
    private final MessagingMapper mapper;

    public AccountKafkaListener(AccountResponseMessageListener accountResponseMessageListener, MessagingMapper mapper) {
        this.accountResponseMessageListener = accountResponseMessageListener;
        this.mapper = mapper;
    }

    @Override
    @KafkaListener(id = "${kafka-consumer-config.account-group-id}", topics = "${authorization-service.account-response-topic-name}")
    public void receive(
            @Payload List<AccountResponseAvroModel> messages,
            @Header(KafkaHeaders.RECEIVED_KEY) List<String> keys,
            @Header(KafkaHeaders.RECEIVED_PARTITION) List<Integer> partitions,
            @Header(KafkaHeaders.OFFSET) List<Long> offsets) {
        log.info("{} number of account messages received with keys {}, partitions {} and offsets {}",
                messages.size(),
                keys.toString(),
                partitions.toString(),
                offsets.toString());
        messages.forEach((accountResponseAvroModel -> {
            accountResponseMessageListener.accountCreated(mapper.accountResponseAvroModelToAccountResponse(accountResponseAvroModel));
        }));
    }
}
