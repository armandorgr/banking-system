package com.banking.system.authorization.service.container;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Authorization Service entry point.
 *
 * Component scan covers all sub-packages across modules because they share
 * the root package 'com.authservice'.
 */
@EnableScheduling
@SpringBootApplication(scanBasePackages = "com.banking.system")
@EntityScan(basePackages = {"com.banking.system.authorization.service.dataaccess.entity", "com.banking.system.common.dataaccess.entity"})
@EnableJpaRepositories(basePackages = {"com.banking.system.authorization.service.dataaccess.repository", "com.banking.system.common.dataaccess.repository"})
public class AuthorizationServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(AuthorizationServiceApplication.class, args);
    }
}
