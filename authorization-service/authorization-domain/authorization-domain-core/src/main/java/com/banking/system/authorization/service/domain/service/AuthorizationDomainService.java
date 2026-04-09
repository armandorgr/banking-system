package com.banking.system.authorization.service.domain.service;

import com.banking.system.authorization.service.domain.entity.RefreshToken;
import com.banking.system.authorization.service.domain.entity.RevokedToken;
import com.banking.system.authorization.service.domain.entity.User;
import com.banking.system.authorization.service.domain.event.UserCreatedEvent;
import com.banking.system.authorization.service.domain.valueobject.AccountId;

import java.time.ZonedDateTime;

public interface AuthorizationDomainService {
    public UserCreatedEvent validateAndInitiateUserRegistration(User user);

    public void validateRefreshToken(RefreshToken refreshToken);

    public RevokedToken createRevokedToken(String jti, User user, ZonedDateTime expiresAt);

    public void associateAccount(User user, AccountId accountId);
}
