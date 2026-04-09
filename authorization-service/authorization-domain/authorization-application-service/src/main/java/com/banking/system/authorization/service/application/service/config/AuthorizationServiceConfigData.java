package com.banking.system.authorization.service.application.service.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ConfigurationProperties(prefix = "authorization-service")
public class AuthorizationServiceConfigData {
    private String accountRequestTopicName;
    private String accountResponseTopicName;
}
