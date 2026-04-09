package com.banking.system.account.service.dataaccess.adapter;

import com.banking.system.account.service.application.service.port.output.repository.AccountRepository;
import com.banking.system.account.service.dataaccess.mapper.DataAccessMapper;
import com.banking.system.account.service.dataaccess.repository.AccountJpaRepository;
import com.banking.system.account.service.domain.entity.Account;
import com.banking.system.account.service.domain.valueobject.AccountId;
import com.banking.system.common.domain.valueobject.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class AccountRepositoryAdapter implements AccountRepository {

    private final AccountJpaRepository jpaRepository;
    private final DataAccessMapper mapper;

    @Override
    public Account save(Account account) {
        return mapper.jpaToAccount(
                jpaRepository.save(mapper.accountToJpa(account)));
    }

    @Override
    public Optional<Account> findById(AccountId accountId) {
        return jpaRepository.findById(accountId.getValue())
                .map(mapper::jpaToAccount);
    }

    @Override
    public Optional<Account> findByUserId(UserId userId) {
        return jpaRepository.findByUserId(userId.getValue())
                .map(mapper::jpaToAccount);
    }
}
