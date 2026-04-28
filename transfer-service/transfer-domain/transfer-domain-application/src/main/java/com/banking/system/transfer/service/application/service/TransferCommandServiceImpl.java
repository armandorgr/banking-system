package com.banking.system.transfer.service.application.service;

import com.banking.system.transfer.service.application.service.dto.request.TransferRequest;
import com.banking.system.transfer.service.application.service.dto.response.TransferResponse;
import com.banking.system.transfer.service.application.service.mapper.TransferDomainMapper;
import com.banking.system.transfer.service.application.service.port.input.service.TransferCommandService;
import com.banking.system.transfer.service.application.service.port.output.repository.TransferRepository;
import com.banking.system.transfer.service.domain.entity.Transfer;
import com.banking.system.transfer.service.domain.service.TransferDomainService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
public class TransferCommandServiceImpl implements TransferCommandService {
    private final TransferRepository transferRepository;
    private final TransferDomainMapper domainMapper;
    private final TransferDomainService domainService;

    public TransferCommandServiceImpl(TransferRepository transferRepository, TransferDomainMapper domainMapper, TransferDomainService domainService) {
        this.transferRepository = transferRepository;
        this.domainMapper = domainMapper;
        this.domainService = domainService;
    }

    @Transactional
    @Override
    public TransferResponse createTransfer(TransferRequest request) {
        Transfer transfer = domainMapper.transferRequestToTransfer(request);
        log.info("Validating transfer");
        domainService.validateAndInitiateTransfer(transfer);
        Transfer saved = transferRepository.save(transfer);
        log.info("Transfer saved with id: {}", saved.getId().getValue());
        return domainMapper.transferToResponse(saved);
    }
}
