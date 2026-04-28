package com.banking.system.transfer.service.container.config;

import com.banking.system.transfer.service.domain.service.TransferDomainService;
import com.banking.system.transfer.service.domain.service.TransferDomainServiceImpl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class BeanConfiguration {
    @Bean
    public TransferDomainService transferDomainService() {
        return new TransferDomainServiceImpl();
    }

    ;
}
