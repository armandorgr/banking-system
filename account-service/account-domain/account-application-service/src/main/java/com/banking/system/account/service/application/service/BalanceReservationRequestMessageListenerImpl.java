package com.banking.system.account.service.application.service;

import com.banking.system.account.service.application.service.dto.message.BalanceReservationRequest;
import com.banking.system.account.service.application.service.port.input.message.listener.BalanceReservationRequestMessageListener;
import com.banking.system.account.service.application.service.saga.BalanceReservationSagaStep;
import com.banking.system.account.service.domain.exception.AccountDomainException;
import com.banking.system.account.service.domain.exception.AccountNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.UUID;

/**
 * Account-side handler for balance reservation requests coming from transfer-service.
 * Delegates to {@link BalanceReservationSagaStep} so success and failure run in
 * separate atomic transactions (avoids the rollback-only contamination of the
 * outer transaction when the inner reservation fails).
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class BalanceReservationRequestMessageListenerImpl implements BalanceReservationRequestMessageListener {

    private final BalanceReservationSagaStep sagaStep;

    @Override
    public void reserveBalance(BalanceReservationRequest request) {
        UUID sagaId = UUID.fromString(request.getSagaId());
        log.info("Reserving balance for sagaId={} transferId={} fromAccount={} amount={}",
                sagaId, request.getTransferId(), request.getFromAccountId(), request.getAmount());

        try {
            sagaStep.processSuccess(request, sagaId);
            log.info("Balance reserved for sagaId={}", sagaId);
        } catch (AccountDomainException | AccountNotFoundException ex) {
            log.warn("Balance reservation failed for sagaId={} reason={}", sagaId, ex.getMessage());
            sagaStep.processFailure(request, sagaId, ex.getMessage());
        }
    }
}
