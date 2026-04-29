package com.banking.system.account.service.application.service.port.input.message.listener;

import com.banking.system.account.service.application.service.dto.message.BalanceReservationRequest;

public interface BalanceReservationRequestMessageListener {
    void reserveBalance(BalanceReservationRequest request);
}
