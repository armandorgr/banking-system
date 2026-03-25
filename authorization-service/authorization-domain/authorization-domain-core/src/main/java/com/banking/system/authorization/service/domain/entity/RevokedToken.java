package com.banking.system.authorization.service.domain.entity;

import com.banking.system.common.domain.entity.BaseEntity;
import com.banking.system.authorization.service.domain.valueobject.TokenId;
import com.banking.system.common.domain.valueobject.UserId;
import java.time.ZonedDateTime;

/**
 * Represents a revoked Access Token (JWT blacklist entry).
 * Stored by JTI claim; checked by the security filter on every request.
 */
public class RevokedToken extends BaseEntity<TokenId> {

    private String jti;
    private UserId userId;
    private ZonedDateTime revokedAt;
    private ZonedDateTime expiresAt;

    private RevokedToken(Builder builder) {
        super.setId(builder.id);
        jti = builder.jti;
        userId = builder.userId;
        revokedAt = builder.revokedAt;
        expiresAt = builder.expiresAt;
    }

    public String getJti() {
        return jti;
    }

    public UserId getUserId() {
        return userId;
    }

    public ZonedDateTime getRevokedAt() {
        return revokedAt;
    }

    public ZonedDateTime getExpiresAt() {
        return expiresAt;
    }


    public static final class Builder {
        private TokenId id;
        private String jti;
        private UserId userId;
        private ZonedDateTime revokedAt;
        private ZonedDateTime expiresAt;

        private Builder() {
        }

        public static Builder builder() {
            return new Builder();
        }

        public Builder id(TokenId val) {
            id = val;
            return this;
        }

        public Builder jti(String val) {
            jti = val;
            return this;
        }

        public Builder userId(UserId val) {
            userId = val;
            return this;
        }

        public Builder revokedAt(ZonedDateTime val) {
            revokedAt = val;
            return this;
        }

        public Builder expiresAt(ZonedDateTime val) {
            expiresAt = val;
            return this;
        }

        public RevokedToken build() {
            return new RevokedToken(this);
        }
    }
}
