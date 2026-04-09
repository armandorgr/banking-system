package com.banking.system.account.service.messaging.listener;

import com.banking.system.account.service.application.service.port.input.message.listener.UserMessageListener;
import com.banking.system.account.service.messaging.mapper.AccountMessagingDataMapper;
import com.banking.system.kafka.avro.model.AccountRequestAvroModel;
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
public class UserKafkaListener implements KafkaConsumer<AccountRequestAvroModel> {

    private final UserMessageListener userMessageListener;
    private final AccountMessagingDataMapper accountMessagingDataMapper;

    public UserKafkaListener(UserMessageListener userMessageListener, AccountMessagingDataMapper accountMessagingDataMapper) {
        this.userMessageListener = userMessageListener;
        this.accountMessagingDataMapper = accountMessagingDataMapper;
    }

    @Override
    @KafkaListener(id = "${kafka-consumer-config.user-group-id}", topics = "${account-service.account-request-topic-name}")
    public void receive(
            @Payload List<AccountRequestAvroModel> messages,
            @Header(KafkaHeaders.RECEIVED_KEY) List<String> keys,
            @Header(KafkaHeaders.RECEIVED_PARTITION) List<Integer> partitions,
            @Header(KafkaHeaders.OFFSET) List<Long> offsets) {
        log.info("{} number of user create messages received with keys {}, partitions {} and offsets {}",
                messages.size(),
                keys.toString(),
                partitions.toString(),
                offsets.toString());
        messages.forEach((accountRequestAvroModel) -> {
            userMessageListener.userCreated(accountMessagingDataMapper.userCreatedAvroModelToUserModel(accountRequestAvroModel));
        });
    }
}
