package com.banking.system.transfer.service.application.service.port.input.message.listener;

import com.banking.system.transfer.service.application.service.dto.message.BalanceConfirmationResponse;

public interface BalanceConfirmationResponseMessageListener {
    void balanceConfirmed(BalanceConfirmationResponse response);

    void balanceConfirmationFailed(BalanceConfirmationResponse response);
}
