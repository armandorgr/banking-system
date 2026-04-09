package com.banking.system.account.service.container;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication(scanBasePackages = "com.banking.system")
@EntityScan(basePackages = {"com.banking.system.account.service.dataaccess.entity","com.banking.system.common.dataaccess.entity"})
@EnableJpaRepositories(basePackages = {"com.banking.system.account.service.dataaccess.repository","com.banking.system.common.dataaccess.repository"})
public class AccountServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(AccountServiceApplication.class, args);
    }
}
