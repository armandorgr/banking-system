package com.banking.system.common.dataaccess;

import com.banking.system.common.dataaccess.adapter.RevokedTokenQueryHelperImpl;
import com.banking.system.common.dataaccess.repository.GlobalRevokedTokenJpaRepository;
import com.banking.systema.common.security.query.RevokedTokenQueryHelper;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;

@AutoConfiguration
public class DataAccessAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public RevokedTokenQueryHelper revokedTokenQueryHelper(@Qualifier("globalRevokedTokenJpaRepository") GlobalRevokedTokenJpaRepository globalRevokedTokenJpaRepository){
        return new RevokedTokenQueryHelperImpl(globalRevokedTokenJpaRepository);
    }
}
