package com.banking.system.transfer.service.application.service;

import com.banking.system.outbox.model.OutboxStatus;
import com.banking.system.saga.SagaStatus;
import com.banking.system.transfer.service.application.service.dto.message.BalanceReservationResponse;
import com.banking.system.transfer.service.application.service.helper.TransferOutboxHelper;
import com.banking.system.transfer.service.application.service.outbox.model.BalanceConfirmationRequestPayload;
import com.banking.system.transfer.service.application.service.port.input.message.listener.BalanceResponseMessageListener;
import com.banking.system.transfer.service.application.service.port.output.repository.TransferRepository;
import com.banking.system.transfer.service.domain.entity.Transfer;
import com.banking.system.transfer.service.domain.exception.TransferDomainException;
import com.banking.system.transfer.service.domain.service.TransferDomainService;
import com.banking.system.transfer.service.domain.valueobject.TransferId;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.UUID;

/**
 * Saga step in transfer-service that reacts to balance reservation responses
 * coming from account-service:
 * <ul>
 *   <li>SUCCESS → mark transfer RESERVED + insert BalanceConfirmationRequest outbox</li>
 *   <li>FAILED  → mark transfer FAILED</li>
 * </ul>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class BalanceResponseMessageListenerImpl implements BalanceResponseMessageListener {

    private final TransferRepository transferRepository;
    private final TransferDomainService transferDomainService;
    private final TransferOutboxHelper transferOutboxHelper;

    @Override
    @Transactional
    public void balanceReserved(BalanceReservationResponse response) {
        log.info("Processing successful balance reservation. sagaId={} transferId={} reservationId={}",
                response.getSagaId(), response.getTransferId(), response.getReservationId());

        Transfer transfer = loadTransfer(response.getTransferId());
        transferDomainService.markReserved(transfer);
        transferRepository.save(transfer);

        BalanceConfirmationRequestPayload payload = BalanceConfirmationRequestPayload.builder()
                .transferId(response.getTransferId())
                .accountId(response.getAccountId())
                .reservationId(response.getReservationId())
                .createdAt(ZonedDateTime.now(ZoneId.of("UTC")))
                .build();

        transferOutboxHelper.saveBalanceConfirmationRequestOutboxMessage(
                payload,
                UUID.fromString(response.getSagaId()),
                SagaStatus.PROCESSING,
                OutboxStatus.STARTED);

        log.info("Transfer {} marked RESERVED. Confirmation request enqueued.", response.getTransferId());
    }

    @Override
    @Transactional
    public void balanceReservationFailed(BalanceReservationResponse response) {
        log.info("Processing failed balance reservation. sagaId={} transferId={} reason={}",
                response.getSagaId(), response.getTransferId(), response.getReason());

        Transfer transfer = loadTransfer(response.getTransferId());
        transferDomainService.fail(transfer, response.getReason());
        transferRepository.save(transfer);

        log.info("Transfer {} marked FAILED.", response.getTransferId());
    }

    private Transfer loadTransfer(String transferId) {
        return transferRepository.findById(TransferId.of(UUID.fromString(transferId)))
                .orElseThrow(() -> new TransferDomainException(
                        "Transfer not found with id: " + transferId));
    }
}
