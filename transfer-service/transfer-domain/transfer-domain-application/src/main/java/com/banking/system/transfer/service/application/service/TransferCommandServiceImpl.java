package com.banking.system.transfer.service.application.service;

import com.banking.system.outbox.model.OutboxStatus;
import com.banking.system.saga.SagaStatus;
import com.banking.system.transfer.service.application.service.dto.request.TransferRequest;
import com.banking.system.transfer.service.application.service.dto.response.TransferResponse;
import com.banking.system.transfer.service.application.service.helper.TransferOutboxHelper;
import com.banking.system.transfer.service.application.service.mapper.TransferDomainMapper;
import com.banking.system.transfer.service.application.service.outbox.model.BalanceReservationRequestPayload;
import com.banking.system.transfer.service.application.service.port.input.service.TransferCommandService;
import com.banking.system.transfer.service.application.service.port.output.repository.TransferRepository;
import com.banking.system.transfer.service.domain.entity.Transfer;
import com.banking.system.transfer.service.domain.service.TransferDomainService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class TransferCommandServiceImpl implements TransferCommandService {

    private final TransferRepository transferRepository;
    private final TransferDomainMapper domainMapper;
    private final TransferDomainService domainService;
    private final TransferOutboxHelper transferOutboxHelper;

    @Transactional
    @Override
    public TransferResponse createTransfer(TransferRequest request) {
        Transfer transfer = domainMapper.transferRequestToTransfer(request);
        log.info("Validating transfer");
        domainService.validateAndInitiateTransfer(transfer);
        Transfer saved = transferRepository.save(transfer);
        log.info("Transfer saved with id: {}", saved.getId().getValue());

        UUID sagaId = UUID.randomUUID();
        BalanceReservationRequestPayload payload = BalanceReservationRequestPayload.builder()
                .transferId(saved.getId().getValue().toString())
                .fromAccountId(saved.getFromAccountId().getValue().toString())
                .toAccountId(saved.getToAccountId().getValue().toString())
                .amount(saved.getAmount().getAmount())
                .createdAt(saved.getCreadtedAt())
                .build();

        transferOutboxHelper.saveBalanceReservationRequestOutboxMessage(
                payload,
                sagaId,
                SagaStatus.STARTED,
                OutboxStatus.STARTED);

        return domainMapper.transferToResponse(saved);
    }
}
