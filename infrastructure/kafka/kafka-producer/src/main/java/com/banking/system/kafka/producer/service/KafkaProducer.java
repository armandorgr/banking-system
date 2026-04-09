package com.banking.system.kafka.producer.service;

import jakarta.annotation.PreDestroy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.avro.specific.SpecificRecordBase;
import org.springframework.kafka.KafkaException;
import org.springframework.kafka.core.KafkaProducerException;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;

import java.io.Serializable;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;

/**
 * Generic Kafka producer service.
 * Sends Avro-serialized messages to the specified topic and invokes a callback on completion.
 *
 * @param <K> message key type
 * @param <V> Avro message value type
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class KafkaProducer<K extends Serializable, V extends SpecificRecordBase> {

    private final KafkaTemplate<K, V> kafkaTemplate;

    /**
     * Sends a message asynchronously. The callback receives the result or exception.
     *
     * @param topicName target Kafka topic
     * @param key       message key (used for partition routing)
     * @param message   Avro message payload
     * @param callback  invoked on success or failure
     */
    public void send(String topicName, K key, V message,
                     BiConsumer<SendResult<K, V>, Throwable> callback) {

        log.info("Sending message to topic='{}' key='{}'", topicName, key);
        try {
            CompletableFuture<SendResult<K, V>> future = kafkaTemplate.send(topicName, key, message);
            future.whenComplete(callback);
        } catch (KafkaException e) {
            log.error("Error on kafka producer with key: {}, message: {} and exception: {}", key, message,
                    e.getMessage());
            throw e;
        }
    }

    @PreDestroy
    public void close() {
        if (kafkaTemplate != null) {
            log.info("Closing kafka producer!");
            kafkaTemplate.destroy();
        }
    }
}
