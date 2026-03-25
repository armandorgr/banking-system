package com.banking.system.authorization.service.application.service.port.output.repository;

import com.banking.system.authorization.service.domain.entity.RefreshToken;
import com.banking.system.common.domain.valueobject.UserId;

import java.util.Optional;

/**
 * Output port: contract for RefreshToken persistence.
 */
public interface RefreshTokenRepository {

    RefreshToken save(RefreshToken refreshToken);

    Optional<RefreshToken> findByToken(String token);

    void deleteByUserId(UserId userId);

    void deleteByToken(String token);
}
