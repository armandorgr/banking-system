package com.banking.system.transfer.service.application.service.port.input.service;

import com.banking.system.transfer.service.application.service.dto.request.TransferRequest;
import com.banking.system.transfer.service.application.service.dto.response.TransferResponse;

public interface TransferCommandService {
    TransferResponse createTransfer(TransferRequest request);
}
