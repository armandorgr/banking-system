package com.banking.system.transfer.service.application.service;

import com.banking.system.transfer.service.application.service.dto.message.BalanceConfirmationResponse;
import com.banking.system.transfer.service.application.service.port.input.message.listener.BalanceConfirmationResponseMessageListener;
import com.banking.system.transfer.service.application.service.port.output.repository.TransferRepository;
import com.banking.system.transfer.service.domain.entity.Transfer;
import com.banking.system.transfer.service.domain.exception.TransferDomainException;
import com.banking.system.transfer.service.domain.service.TransferDomainService;
import com.banking.system.transfer.service.domain.valueobject.TransferId;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Final saga step in transfer-service: reacts to confirmation responses from
 * account-service.
 * <ul>
 *   <li>SUCCESS → mark transfer COMPLETED (LedgerService event TODO)</li>
 *   <li>FAILED  → mark transfer FAILED</li>
 * </ul>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class BalanceConfirmationResponseMessageListenerImpl implements BalanceConfirmationResponseMessageListener {

    private final TransferRepository transferRepository;
    private final TransferDomainService transferDomainService;

    @Override
    @Transactional
    public void balanceConfirmed(BalanceConfirmationResponse response) {
        log.info("Processing successful balance confirmation. sagaId={} transferId={} reservationId={}",
                response.getSagaId(), response.getTransferId(), response.getReservationId());

        Transfer transfer = loadTransfer(response.getTransferId());
        transferDomainService.complete(transfer);
        transferRepository.save(transfer);

        // TODO: dispatch TransferCompletedEvent to ledger.events for LedgerService
        log.info("Transfer {} marked COMPLETED.", response.getTransferId());
    }

    @Override
    @Transactional
    public void balanceConfirmationFailed(BalanceConfirmationResponse response) {
        log.info("Processing failed balance confirmation. sagaId={} transferId={} reason={}",
                response.getSagaId(), response.getTransferId(), response.getReason());

        Transfer transfer = loadTransfer(response.getTransferId());
        transferDomainService.fail(transfer, response.getReason());
        transferRepository.save(transfer);

        log.info("Transfer {} marked FAILED after confirmation rejection.", response.getTransferId());
    }

    private Transfer loadTransfer(String transferId) {
        return transferRepository.findById(TransferId.of(UUID.fromString(transferId)))
                .orElseThrow(() -> new TransferDomainException(
                        "Transfer not found with id: " + transferId));
    }
}
