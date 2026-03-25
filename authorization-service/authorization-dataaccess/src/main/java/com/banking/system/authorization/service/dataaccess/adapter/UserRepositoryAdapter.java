package com.banking.system.authorization.service.dataaccess.adapter;

import com.banking.system.authorization.service.application.service.port.output.repository.UserRepository;
import com.banking.system.authorization.service.dataaccess.mapper.DataAccessMapper;
import com.banking.system.authorization.service.dataaccess.repository.UserJpaRepository;
import com.banking.system.authorization.service.domain.entity.User;
import com.banking.system.authorization.service.domain.valueobject.Email;
import com.banking.system.common.domain.valueobject.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * Adapter: implements the UserRepository output port using Spring Data JPA.
 */
@Component
@RequiredArgsConstructor
public class UserRepositoryAdapter implements UserRepository {

    private final UserJpaRepository jpaRepository;
    private final DataAccessMapper  mapper;

    @Override
    public User save(User user) {
        return mapper.jpaToUser(jpaRepository.save(mapper.userToJpa(user)));
    }

    @Override
    public Optional<User> findById(UserId userId) {
        return jpaRepository.findById(userId.getValue()).map(mapper::jpaToUser);
    }

    @Override
    public Optional<User> findByEmail(Email email) {
        return jpaRepository.findByEmail(email.getValue()).map(mapper::jpaToUser);
    }

    @Override
    public boolean existsByEmail(Email email) {
        return jpaRepository.existsByEmail(email.getValue());
    }

    @Override
    public void deleteById(UserId userId) {
        jpaRepository.deleteById(userId.getValue());
    }
}
