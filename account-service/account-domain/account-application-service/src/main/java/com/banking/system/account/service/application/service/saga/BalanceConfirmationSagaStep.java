package com.banking.system.account.service.application.service.saga;

import com.banking.system.account.service.application.service.dto.message.BalanceConfirmationRequest;
import com.banking.system.account.service.application.service.helper.AccountOutboxHelper;
import com.banking.system.account.service.application.service.outbox.model.BalanceConfirmationResponsePayload;
import com.banking.system.account.service.application.service.port.input.service.AccountCommandService;
import com.banking.system.outbox.model.OutboxStatus;
import com.banking.system.saga.SagaStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.UUID;

/**
 * Atomic transactions for the balance-confirmation saga step on the account side.
 * Same rationale as {@link BalanceReservationSagaStep} for the split.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class BalanceConfirmationSagaStep {

    private final AccountCommandService accountCommandService;
    private final AccountOutboxHelper accountOutboxHelper;

    @Transactional
    public void processSuccess(BalanceConfirmationRequest request, UUID sagaId) {
        accountCommandService.confirmReservation(UUID.fromString(request.getReservationId()));

        accountOutboxHelper.saveBalanceConfirmationResponseOutboxMessage(
                BalanceConfirmationResponsePayload.builder()
                        .transferId(request.getTransferId())
                        .accountId(request.getAccountId())
                        .reservationId(request.getReservationId())
                        .status("SUCCESS")
                        .reason(null)
                        .createdAt(ZonedDateTime.now(ZoneId.of("UTC")))
                        .build(),
                sagaId,
                SagaStatus.SUCCEEDED,
                OutboxStatus.STARTED);
    }

    @Transactional
    public void processFailure(BalanceConfirmationRequest request, UUID sagaId, String reason) {
        accountOutboxHelper.saveBalanceConfirmationResponseOutboxMessage(
                BalanceConfirmationResponsePayload.builder()
                        .transferId(request.getTransferId())
                        .accountId(request.getAccountId())
                        .reservationId(request.getReservationId())
                        .status("FAILED")
                        .reason(reason)
                        .createdAt(ZonedDateTime.now(ZoneId.of("UTC")))
                        .build(),
                sagaId,
                SagaStatus.FAILED,
                OutboxStatus.STARTED);
    }
}
