package com.banking.systema.common.security;

import com.banking.systema.common.security.filter.JwtAuthenticationFilter;
import com.banking.systema.common.security.query.RevokedTokenQueryHelper;
import com.banking.systema.common.security.validator.TokenValidator;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;

@AutoConfiguration
public class SecurityAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public JwtAuthenticationFilter jwtAuthenticationFilter(TokenValidator tokenValidator, RevokedTokenQueryHelper revokedTokenQueryHelper){
        return new JwtAuthenticationFilter(tokenValidator, revokedTokenQueryHelper);
    }
}