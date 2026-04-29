package com.banking.system.account.service.application.service;

import com.banking.system.account.service.application.service.dto.message.BalanceConfirmationRequest;
import com.banking.system.account.service.application.service.port.input.message.listener.BalanceConfirmationRequestMessageListener;
import com.banking.system.account.service.application.service.saga.BalanceConfirmationSagaStep;
import com.banking.system.account.service.domain.exception.AccountDomainException;
import com.banking.system.account.service.domain.exception.AccountNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.UUID;

/**
 * Account-side handler for balance confirmation requests coming from transfer-service.
 * Delegates to {@link BalanceConfirmationSagaStep} for the same atomic-transaction
 * reasoning as {@link BalanceReservationRequestMessageListenerImpl}.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class BalanceConfirmationRequestMessageListenerImpl implements BalanceConfirmationRequestMessageListener {

    private final BalanceConfirmationSagaStep sagaStep;

    @Override
    public void confirmReservation(BalanceConfirmationRequest request) {
        UUID sagaId = UUID.fromString(request.getSagaId());
        log.info("Confirming reservation for sagaId={} reservationId={}", sagaId, request.getReservationId());

        try {
            sagaStep.processSuccess(request, sagaId);
            log.info("Reservation confirmed for sagaId={}", sagaId);
        } catch (AccountDomainException | AccountNotFoundException ex) {
            log.warn("Reservation confirmation failed for sagaId={} reason={}", sagaId, ex.getMessage());
            sagaStep.processFailure(request, sagaId, ex.getMessage());
        }
    }
}
