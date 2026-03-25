package com.banking.system.authorization.service.container.config;

import com.banking.system.authorization.service.domain.service.AuthorizationDomainService;
import com.banking.system.authorization.service.domain.service.AuthorizationDomainServiceImpl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Wires the domain service implementation as a Spring bean.
 * Kept in the container module to avoid Spring dependencies in domain-core.
 */
@Configuration
public class BeanConfiguration {

    @Bean
    public AuthorizationDomainService authorizationDomainService() {
        return new AuthorizationDomainServiceImpl();
    }
}
