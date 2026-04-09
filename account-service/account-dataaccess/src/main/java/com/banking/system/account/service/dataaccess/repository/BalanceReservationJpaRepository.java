package com.banking.system.account.service.dataaccess.repository;

import com.banking.system.account.service.dataaccess.entity.BalanceReservationJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface BalanceReservationJpaRepository
        extends JpaRepository<BalanceReservationJpaEntity, UUID> {

    List<BalanceReservationJpaEntity> findByAccountIdAndStatus(UUID accountId, String status);
}
