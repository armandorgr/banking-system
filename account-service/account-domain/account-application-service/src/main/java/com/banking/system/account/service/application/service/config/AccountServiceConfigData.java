package com.banking.system.account.service.application.service.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ConfigurationProperties(prefix = "account-service")
public class AccountServiceConfigData {
    private String accountRequestTopicName;
    private String accountResponseTopicName;
    private String balanceReservationRequestTopicName;
    private String balanceReservationResponseTopicName;
    private String balanceConfirmationRequestTopicName;
    private String balanceConfirmationResponseTopicName;
}
