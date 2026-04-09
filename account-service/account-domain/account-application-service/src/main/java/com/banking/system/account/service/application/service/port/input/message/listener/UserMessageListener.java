package com.banking.system.account.service.application.service.port.input.message.listener;

import com.banking.system.account.service.application.service.dto.message.accountRequest;

public interface UserMessageListener {
    void userCreated(accountRequest userModel);
}
