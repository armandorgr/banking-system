package com.banking.system.account.service.application.service.saga;

import com.banking.system.account.service.application.service.dto.message.BalanceReservationRequest;
import com.banking.system.account.service.application.service.dto.request.ReserveBalanceCommand;
import com.banking.system.account.service.application.service.dto.response.BalanceReservedResponse;
import com.banking.system.account.service.application.service.helper.AccountOutboxHelper;
import com.banking.system.account.service.application.service.outbox.model.BalanceReservationResponsePayload;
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
 * Two atomic transactions for the balance-reservation saga step on the account side.
 * Splitting success and failure into separate {@code @Transactional} methods on a
 * dedicated bean is required so that a failure in {@link AccountCommandService#reserveBalance}
 * (which marks the surrounding transaction rollback-only) does not block the FAILED
 * outbox write.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class BalanceReservationSagaStep {

    private final AccountCommandService accountCommandService;
    private final AccountOutboxHelper accountOutboxHelper;

    @Transactional
    public void processSuccess(BalanceReservationRequest request, UUID sagaId) {
        BalanceReservedResponse reserved = accountCommandService.reserveBalance(
                ReserveBalanceCommand.builder()
                        .accountId(UUID.fromString(request.getFromAccountId()))
                        .amount(request.getAmount())
                        .transferId(UUID.fromString(request.getTransferId()))
                        .build());

        accountOutboxHelper.saveBalanceReservationResponseOutboxMessage(
                BalanceReservationResponsePayload.builder()
                        .transferId(request.getTransferId())
                        .reservationId(reserved.getReservationId().toString())
                        .accountId(reserved.getAccountId().toString())
                        .amount(reserved.getAmount())
                        .status("SUCCESS")
                        .reason(null)
                        .createdAt(ZonedDateTime.now(ZoneId.of("UTC")))
                        .build(),
                sagaId,
                SagaStatus.PROCESSING,
                OutboxStatus.STARTED);
    }

    @Transactional
    public void processFailure(BalanceReservationRequest request, UUID sagaId, String reason) {
        accountOutboxHelper.saveBalanceReservationResponseOutboxMessage(
                BalanceReservationResponsePayload.builder()
                        .transferId(request.getTransferId())
                        .reservationId(null)
                        .accountId(request.getFromAccountId())
                        .amount(request.getAmount())
                        .status("FAILED")
                        .reason(reason)
                        .createdAt(ZonedDateTime.now(ZoneId.of("UTC")))
                        .build(),
                sagaId,
                SagaStatus.FAILED,
                OutboxStatus.STARTED);
    }
}
