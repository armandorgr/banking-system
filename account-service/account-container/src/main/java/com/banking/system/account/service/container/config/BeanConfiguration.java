package com.banking.system.account.service.container.config;

import com.banking.system.account.service.domain.service.AccountDomainService;
import com.banking.system.account.service.domain.service.AccountDomainServiceImpl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class BeanConfiguration {

    @Bean
    public AccountDomainService accountDomainService() {
        return new AccountDomainServiceImpl();
    }
}
