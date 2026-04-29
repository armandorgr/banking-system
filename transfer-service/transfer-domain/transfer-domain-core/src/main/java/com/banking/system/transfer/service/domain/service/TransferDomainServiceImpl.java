package com.banking.system.transfer.service.domain.service;

import com.banking.system.transfer.service.domain.entity.Transfer;
import com.banking.system.transfer.service.domain.event.TransferCompletedEvent;
import com.banking.system.transfer.service.domain.event.TransferCreatedEvent;
import com.banking.system.transfer.service.domain.event.TransferFailedEvent;

public class TransferDomainServiceImpl implements TransferDomainService {
    @Override
    public TransferCreatedEvent validateAndInitiateTransfer(Transfer transfer) {
        return transfer.initializeTransfer();
    }

    @Override
    public void markReserved(Transfer transfer) {
        transfer.markReserved();
    }

    @Override
    public TransferCompletedEvent complete(Transfer transfer) {
        return transfer.complete();
    }

    @Override
    public TransferFailedEvent fail(Transfer transfer, String reason) {
        return transfer.fail(reason);
    }
}
