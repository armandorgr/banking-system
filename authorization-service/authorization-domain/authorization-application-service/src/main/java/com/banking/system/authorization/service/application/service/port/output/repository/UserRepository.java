package com.banking.system.authorization.service.application.service.port.output.repository;

import com.banking.system.authorization.service.domain.entity.User;
import com.banking.system.authorization.service.domain.valueobject.Email;
import com.banking.system.common.domain.valueobject.UserId;

import java.util.Optional;

/**
 * Output port: contract for User persistence.
 * Implemented by the dataaccess adapter — never by the domain.
 */
public interface UserRepository {

    User save(User user);

    Optional<User> findById(UserId userId);

    Optional<User> findByEmail(Email email);

    boolean existsByEmail(Email email);

    void deleteById(UserId userId);
}
