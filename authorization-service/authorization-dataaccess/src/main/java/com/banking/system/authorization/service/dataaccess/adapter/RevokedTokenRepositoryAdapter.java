package com.banking.system.authorization.service.dataaccess.adapter;

import com.banking.system.authorization.service.application.service.port.output.repository.RevokedTokenRepository;
import com.banking.system.authorization.service.dataaccess.mapper.DataAccessMapper;
import com.banking.system.authorization.service.dataaccess.repository.RevokedTokenJpaRepository;
import com.banking.system.authorization.service.domain.entity.RevokedToken;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.time.ZonedDateTime;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class RevokedTokenRepositoryAdapter implements RevokedTokenRepository {

    private final RevokedTokenJpaRepository jpaRepository;
    private final DataAccessMapper          mapper;

    @Override
    public RevokedToken save(RevokedToken revokedToken) {
        return mapper.jpaToRevokedToken(
                jpaRepository.save(mapper.revokedTokenToJpa(revokedToken)));
    }

    @Override
    public Optional<RevokedToken> findByJti(String jti) {
        return jpaRepository.findByJti(jti).map(mapper::jpaToRevokedToken);
    }

    @Override
    @Transactional
    public void deleteExpired() {
        jpaRepository.deleteByExpiresAtBefore(ZonedDateTime.now());
    }
}
