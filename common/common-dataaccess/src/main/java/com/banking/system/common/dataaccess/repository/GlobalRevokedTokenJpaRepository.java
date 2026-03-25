package com.banking.system.common.dataaccess.repository;

import com.banking.system.common.dataaccess.entity.RevokedTokenJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface GlobalRevokedTokenJpaRepository extends JpaRepository<RevokedTokenJpaEntity, UUID> {
    boolean existsByJti(String jti);
}
