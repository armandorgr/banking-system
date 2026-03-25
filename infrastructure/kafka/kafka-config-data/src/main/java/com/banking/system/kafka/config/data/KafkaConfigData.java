package com.banking.system.kafka.config.data;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * General Kafka broker configuration mapped from application.yml.
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "kafka-config")
public class KafkaConfigData {

    private String bootstrapServers;
    private String schemaRegistryUrlKey;   // kept for compatibility, unused without Schema Registry
    private String schemaRegistryUrl;
    private Integer numOfPartitions;
    private Short replicationFactor;

    // Topic names
    private String authorizationEventsTopicName;
}
