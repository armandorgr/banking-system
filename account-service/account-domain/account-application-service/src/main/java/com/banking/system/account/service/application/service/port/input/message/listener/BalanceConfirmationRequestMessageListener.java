package com.banking.system.account.service.application.service.port.input.message.listener;

import com.banking.system.account.service.application.service.dto.message.BalanceConfirmationRequest;

public interface BalanceConfirmationRequestMessageListener {
    void confirmReservation(BalanceConfirmationRequest request);
}
