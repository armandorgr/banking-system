package com.banking.system.transfer.service.dataaccess.adapter;

import com.banking.system.transfer.service.application.service.port.output.repository.TransferRepository;
import com.banking.system.transfer.service.dataaccess.mapper.DataAccessMapper;
import com.banking.system.transfer.service.dataaccess.repository.TransferJpaRepository;
import com.banking.system.transfer.service.domain.entity.Transfer;
import com.banking.system.transfer.service.domain.valueobject.TransferId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class TransferRepositoryAdapter implements TransferRepository {
    private final TransferJpaRepository repository;
    private final DataAccessMapper mapper;

    @Override
    public Transfer save(Transfer transfer) {
        return mapper.jpaToTransfer(repository.save(mapper.transferToJpa(transfer)));
    }

    @Override
    public Optional<Transfer> findById(TransferId id) {
        return repository.findById(id.getValue()).map(mapper::jpaToTransfer);
    }
}
