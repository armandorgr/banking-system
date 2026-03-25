package com.banking.system.authorization.service.domain.valueobject;

import com.banking.system.common.domain.valueobject.BaseId;

import java.util.UUID;

/**
 * Strongly-typed identifier for RefreshToken and RevokedToken entities.
 */
public class TokenId extends BaseId<UUID> {

    public TokenId(UUID value) {
        super(value);
    }

    public static TokenId of(UUID value) {
        return new TokenId(value);
    }
}
