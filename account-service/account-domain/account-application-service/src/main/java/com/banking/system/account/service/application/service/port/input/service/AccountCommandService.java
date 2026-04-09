package com.banking.system.account.service.application.service.port.input.service;

import com.banking.system.account.service.application.service.dto.request.CreateAccountRequest;
import com.banking.system.account.service.application.service.dto.request.ReserveBalanceCommand;
import com.banking.system.account.service.application.service.dto.response.BalanceReservedResponse;
import com.banking.system.account.service.application.service.dto.response.CreateAccountResponse;

import java.util.UUID;

public interface AccountCommandService {

    CreateAccountResponse createAccount(CreateAccountRequest request);

    BalanceReservedResponse reserveBalance(ReserveBalanceCommand command);

    void confirmReservation(UUID reservationId);

    void releaseReservation(UUID reservationId);
}
