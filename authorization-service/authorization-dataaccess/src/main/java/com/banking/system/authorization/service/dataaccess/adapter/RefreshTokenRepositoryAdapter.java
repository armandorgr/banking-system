package com.banking.system.authorization.service.dataaccess.adapter;

import com.banking.system.authorization.service.application.service.port.output.repository.RefreshTokenRepository;
import com.banking.system.authorization.service.dataaccess.mapper.DataAccessMapper;
import com.banking.system.authorization.service.dataaccess.repository.RefreshTokenJpaRepository;
import com.banking.system.authorization.service.domain.entity.RefreshToken;
import com.banking.system.common.domain.valueobject.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class RefreshTokenRepositoryAdapter implements RefreshTokenRepository {

    private final RefreshTokenJpaRepository jpaRepository;
    private final DataAccessMapper          mapper;

    @Override
    public RefreshToken save(RefreshToken refreshToken) {
        return mapper.jpaToRefreshToken(
                jpaRepository.save(mapper.refreshTokenToJpa(refreshToken)));
    }

    @Override
    public Optional<RefreshToken> findByToken(String token) {
        return jpaRepository.findByToken(token).map(mapper::jpaToRefreshToken);
    }

    @Override
    @Transactional
    public void deleteByUserId(UserId userId) {
        jpaRepository.deleteByUserId(userId.getValue());
    }

    @Override
    @Transactional
    public void deleteByToken(String token) {
        jpaRepository.deleteByToken(token);
    }
}
