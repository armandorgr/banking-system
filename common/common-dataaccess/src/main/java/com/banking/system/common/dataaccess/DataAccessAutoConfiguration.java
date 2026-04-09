package com.banking.system.common.dataaccess;

import com.banking.system.common.dataaccess.adapter.RevokedTokenQueryHelperImpl;
import com.banking.system.common.dataaccess.repository.GlobalRevokedTokenJpaRepository;
import com.banking.systema.common.security.query.RevokedTokenQueryHelper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.context.annotation.Bean;

@Slf4j
@AutoConfiguration
public class DataAccessAutoConfiguration {

    @Bean
    public RevokedTokenQueryHelper revokedTokenQueryHelper(@Qualifier("globalRevokedTokenJpaRepository") GlobalRevokedTokenJpaRepository globalRevokedTokenJpaRepository){
        log.info("Bean revoked token creado");
        return new RevokedTokenQueryHelperImpl(globalRevokedTokenJpaRepository);
    }
}
