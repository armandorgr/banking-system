package com.banking.system.transfer.service.application.service.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ConfigurationProperties(prefix = "transfer-service")
public class TransferServiceConfigData {
    private String balanceReservationRequestTopicName;
    private String balanceReservationResponseTopicName;
    private String balanceConfirmationRequestTopicName;
    private String balanceConfirmationResponseTopicName;
}
