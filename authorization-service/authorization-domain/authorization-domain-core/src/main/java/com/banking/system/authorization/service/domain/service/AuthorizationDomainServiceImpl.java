package com.banking.system.authorization.service.domain.service;

import com.banking.system.authorization.service.domain.entity.RefreshToken;
import com.banking.system.authorization.service.domain.entity.RevokedToken;
import com.banking.system.authorization.service.domain.entity.User;
import com.banking.system.authorization.service.domain.event.UserCreatedEvent;
import com.banking.system.authorization.service.domain.exception.AuthorizationDomainException;
import com.banking.system.authorization.service.domain.valueobject.AccountId;
import com.banking.system.authorization.service.domain.valueobject.TokenId;
import java.time.ZonedDateTime;
import java.util.UUID;

/**
 * Implementation of domain service logic.
 * No Spring annotations — instantiated by BeanConfiguration in the container module.
 */
public class AuthorizationDomainServiceImpl implements AuthorizationDomainService {

    @Override
    public UserCreatedEvent validateAndInitiateUserRegistration(User user) {
        user.initializeUser();

        // The event was added to the aggregate's internal list; retrieve and return it
        return user.getDomainEvents()
                .stream()
                .filter(e -> e instanceof UserCreatedEvent)
                .map(e -> (UserCreatedEvent) e)
                .findFirst()
                .orElseThrow(() -> new AuthorizationDomainException(
                        "UserCreatedEvent was not raised during registration"));
    }

    @Override
    public void validateRefreshToken(RefreshToken refreshToken) {
        if (refreshToken == null) {
            throw new AuthorizationDomainException("Refresh token is null");
        }
        if (refreshToken.isExpired()) {
            throw new AuthorizationDomainException(
                    "Refresh token has expired, please log in again");
        }
    }

    @Override
    public RevokedToken createRevokedToken(String jti, User user, ZonedDateTime expiresAt) {
        if (jti == null || jti.isBlank()) {
            throw new AuthorizationDomainException("JTI must not be empty");
        }

        return RevokedToken.Builder.builder()
                .id(TokenId.of(UUID.randomUUID()))
                .jti(jti)
                .userId(user.getId())
                .revokedAt(ZonedDateTime.now())
                .expiresAt(expiresAt)
                .build();
    }

    @Override
    public void associateAccount(User user, AccountId accountId) {
        user.associateAccount(accountId);
    }
}
