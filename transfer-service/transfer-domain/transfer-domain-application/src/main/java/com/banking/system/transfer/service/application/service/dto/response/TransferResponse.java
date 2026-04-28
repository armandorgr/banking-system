package com.banking.system.transfer.service.application.service.dto.response;

import com.banking.system.transfer.service.domain.valueobject.TransferStatus;
import lombok.Builder;
import lombok.Getter;

import java.util.UUID;

@Getter
@Builder
public class TransferResponse {
    private final UUID transferId;
    private final TransferStatus status;
}
