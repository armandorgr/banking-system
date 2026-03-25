package com.banking.system.authorization.service.dataaccess.repository;

import com.banking.system.common.dataaccess.entity.RevokedTokenJpaEntity;
import com.banking.system.common.dataaccess.repository.GlobalRevokedTokenJpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.time.ZonedDateTime;
import java.util.Optional;

public interface RevokedTokenJpaRepository extends GlobalRevokedTokenJpaRepository {
    Optional<RevokedTokenJpaEntity> findByJti(String jti);

    @Modifying
    @Query("DELETE FROM RevokedTokenJpaEntity r WHERE r.expiresAt < :now")
    void deleteByExpiresAtBefore(ZonedDateTime now);
}
