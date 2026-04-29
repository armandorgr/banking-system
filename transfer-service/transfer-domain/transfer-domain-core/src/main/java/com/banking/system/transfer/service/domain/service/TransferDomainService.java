package com.banking.system.transfer.service.domain.service;

import com.banking.system.transfer.service.domain.entity.Transfer;
import com.banking.system.transfer.service.domain.event.TransferCompletedEvent;
import com.banking.system.transfer.service.domain.event.TransferCreatedEvent;
import com.banking.system.transfer.service.domain.event.TransferFailedEvent;

public interface TransferDomainService {
    TransferCreatedEvent validateAndInitiateTransfer(Transfer transfer);

    void markReserved(Transfer transfer);

    TransferCompletedEvent complete(Transfer transfer);

    TransferFailedEvent fail(Transfer transfer, String reason);

}
