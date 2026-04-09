package com.banking.system.authorization.service.application.service.port.input.message.listener;

import com.banking.system.authorization.service.application.service.dto.response.AccountResponse;

public interface AccountResponseMessageListener {
    void accountCreated(AccountResponse accountResponse);

    void accountNotCreated(AccountResponse accountResponse);
}
