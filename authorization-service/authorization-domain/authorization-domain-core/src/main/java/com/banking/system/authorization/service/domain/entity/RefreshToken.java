package com.banking.system.authorization.service.domain.entity;

import com.banking.system.authorization.service.domain.valueobject.TokenId;
import com.banking.system.common.domain.entity.BaseEntity;
import com.banking.system.common.domain.valueobject.UserId;
import java.time.ZonedDateTime;


/**
 * Represents a Refresh Token issued to a user.
 * Stored in the database; invalidated explicitly on logout.
 */
public class RefreshToken extends BaseEntity<TokenId> {

    private String token;
    private UserId userId;
    private ZonedDateTime expiryDate;
    private ZonedDateTime createdAt;

    private RefreshToken(Builder builder) {
        super.setId(builder.id);
        token = builder.token;
        userId = builder.userId;
        expiryDate = builder.expiryDate;
        createdAt = builder.createdAt;
    }

    public boolean isExpired() {
        return ZonedDateTime.now().isAfter(expiryDate);
    }

    public String getToken() {
        return token;
    }

    public UserId getUserId() {
        return userId;
    }

    public ZonedDateTime getExpiryDate() {
        return expiryDate;
    }

    public ZonedDateTime getCreatedAt() {
        return createdAt;
    }


    public static final class Builder {
        private TokenId id;
        private String token;
        private UserId userId;
        private ZonedDateTime expiryDate;
        private ZonedDateTime createdAt;

        private Builder() {
        }

        public static Builder builder() {
            return new Builder();
        }

        public Builder id(TokenId val) {
            id = val;
            return this;
        }

        public Builder token(String val) {
            token = val;
            return this;
        }

        public Builder userId(UserId val) {
            userId = val;
            return this;
        }

        public Builder expiryDate(ZonedDateTime val) {
            expiryDate = val;
            return this;
        }

        public Builder createdAt(ZonedDateTime val) {
            createdAt = val;
            return this;
        }

        public RefreshToken build() {
            return new RefreshToken(this);
        }
    }
}
