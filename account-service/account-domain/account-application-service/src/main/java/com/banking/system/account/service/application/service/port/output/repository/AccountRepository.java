package com.banking.system.account.service.application.service.port.output.repository;

import com.banking.system.account.service.domain.entity.Account;
import com.banking.system.account.service.domain.valueobject.AccountId;
import com.banking.system.common.domain.valueobject.UserId;

import java.util.Optional;

public interface AccountRepository {

    Account save(Account account);

    Optional<Account> findById(AccountId accountId);

    Optional<Account> findByUserId(UserId userId);
}
