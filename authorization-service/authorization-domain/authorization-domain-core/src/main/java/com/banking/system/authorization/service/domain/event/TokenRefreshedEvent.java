package com.banking.system.authorization.service.domain.event;

import com.banking.system.authorization.service.domain.entity.RefreshToken;
import com.banking.system.common.domain.event.DomainEvent;

import java.time.ZonedDateTime;

/** Raised when an access token is refreshed using a valid refresh token. */
public class TokenRefreshedEvent implements DomainEvent<RefreshToken> {
    private final RefreshToken refreshToken;
    private final ZonedDateTime createdAt;

    public TokenRefreshedEvent(RefreshToken refreshToken, ZonedDateTime createdAt) {
        this.refreshToken = refreshToken;
        this.createdAt    = createdAt;
    }

    public RefreshToken getRefreshToken() { return refreshToken; }

    @Override
    public ZonedDateTime getCreatedAt() { return createdAt; }
}
