package com.banking.system.transfer.service.application.service.mapper;

import com.banking.system.common.domain.valueobject.Money;
import com.banking.system.transfer.service.application.service.dto.request.TransferRequest;
import com.banking.system.transfer.service.application.service.dto.response.TransferResponse;
import com.banking.system.transfer.service.domain.entity.Transfer;
import com.banking.system.transfer.service.domain.valueobject.AccountId;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface TransferDomainMapper {
    default Transfer transferRequestToTransfer(TransferRequest request) {
        return Transfer.Builder.builder()
                .fromAccountId(new AccountId(request.getFromAccountId()))
                .toAccountId(new AccountId(request.getToAccountId()))
                .amount(new Money(request.getAmount()))
                .build();
    }

    default TransferResponse transferToResponse(Transfer transfer) {
        return TransferResponse.builder()
                .transferId(transfer.getId().getValue())
                .status(transfer.getStatus())
                .build();
    }
}
