package com.banking.system.authorization.service.application.service.port.output.repository;

import com.banking.system.authorization.service.domain.entity.RevokedToken;

import java.util.Optional;

/**
 * Output port: contract for RevokedToken (blacklist) persistence.
 */
public interface RevokedTokenRepository {

    RevokedToken save(RevokedToken revokedToken);

    Optional<RevokedToken> findByJti(String jti);

    /**
     * Cleanup method: removes entries whose expiresAt is in the past.
     */
    void deleteExpired();
}
