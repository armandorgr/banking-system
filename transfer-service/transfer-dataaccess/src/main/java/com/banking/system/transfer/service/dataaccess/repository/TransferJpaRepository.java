package com.banking.system.transfer.service.dataaccess.repository;

import com.banking.system.transfer.service.dataaccess.entity.TransferJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface TransferJpaRepository extends JpaRepository<TransferJpaEntity, UUID> {
}
