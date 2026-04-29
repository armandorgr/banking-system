package com.banking.system.transfer.service.application.service.port.input.message.listener;

import com.banking.system.transfer.service.application.service.dto.message.BalanceReservationResponse;

public interface BalanceResponseMessageListener {
    void balanceReserved(BalanceReservationResponse response);

    void balanceReservationFailed(BalanceReservationResponse response);
}
