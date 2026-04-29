package com.banking.system.authorization.service.dataaccess.mapper;

import com.banking.system.authorization.service.application.service.outbox.model.AuthorizationOutboxMessage;
import com.banking.system.authorization.service.dataaccess.entity.*;
import com.banking.system.authorization.service.domain.entity.RefreshToken;
import com.banking.system.authorization.service.domain.entity.RevokedToken;
import com.banking.system.authorization.service.domain.entity.User;
import com.banking.system.authorization.service.domain.valueobject.Email;
import com.banking.system.authorization.service.domain.valueobject.EncryptedPassword;
import com.banking.system.authorization.service.domain.valueobject.TokenId;
import com.banking.system.authorization.service.domain.valueobject.UserRole;
import com.banking.system.authorization.service.dataaccess.entity.AuthorizationOutboxJpaEntity;
import com.banking.system.authorization.service.dataaccess.entity.RefreshTokenJpaEntity;
import com.banking.system.authorization.service.dataaccess.entity.UserJpaEntity;
import com.banking.system.common.domain.valueobject.UserId;
import com.banking.system.common.dataaccess.entity.RevokedTokenJpaEntity;
import org.mapstruct.Mapper;

/**
 * Converts between JPA entities and domain objects.
 * No field-level @Mapping annotations needed — all conversions use custom default methods.
 */
@Mapper(componentModel = "spring")
public interface DataAccessMapper {

    // ── User ────────────────────────────────────────────────────────────────

    default UserJpaEntity userToJpa(User user) {
        return UserJpaEntity.builder()
                .id(user.getId().getValue())
                .email(user.getEmail().getValue())
                .password(user.getPassword().getValue())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .role(user.getRole().name())
                .enabled(user.isEnabled())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .accountId(user.getAccountId() == null ? null : user.getAccountId().getValue())
                .build();
    }

    default User jpaToUser(UserJpaEntity jpa) {
        return User.Builder.builder()
                .id(UserId.of(jpa.getId()))
                .email(Email.of(jpa.getEmail()))
                .password(EncryptedPassword.of(jpa.getPassword()))
                .firstName(jpa.getFirstName())
                .lastName(jpa.getLastName())
                .role(UserRole.valueOf(jpa.getRole()))
                .enabled(jpa.isEnabled())
                .createdAt(jpa.getCreatedAt())
                .updatedAt(jpa.getUpdatedAt())
                .build();
    }

    // ── RefreshToken ────────────────────────────────────────────────────────

    default RefreshTokenJpaEntity refreshTokenToJpa(RefreshToken token) {
        return RefreshTokenJpaEntity.builder()
                .id(token.getId().getValue())
                .token(token.getToken())
                .userId(token.getUserId().getValue())
                .expiryDate(token.getExpiryDate())
                .createdAt(token.getCreatedAt())
                .build();
    }

    default RefreshToken jpaToRefreshToken(RefreshTokenJpaEntity jpa) {
        return RefreshToken.Builder.builder()
                .id(TokenId.of(jpa.getId()))
                .token(jpa.getToken())
                .userId(UserId.of(jpa.getUserId()))
                .expiryDate(jpa.getExpiryDate())
                .createdAt(jpa.getCreatedAt())
                .build();
    }

    // ── RevokedToken ────────────────────────────────────────────────────────

    default RevokedTokenJpaEntity revokedTokenToJpa(RevokedToken token) {
        return RevokedTokenJpaEntity.builder()
                .id(token.getId().getValue())
                .jti(token.getJti())
                .userId(token.getUserId().getValue())
                .revokedAt(token.getRevokedAt())
                .expiresAt(token.getExpiresAt())
                .build();
    }

    default RevokedToken jpaToRevokedToken(RevokedTokenJpaEntity jpa) {
        return RevokedToken.Builder.builder()
                .id(TokenId.of(jpa.getId()))
                .jti(jpa.getJti())
                .userId(UserId.of(jpa.getUserId()))
                .revokedAt(jpa.getRevokedAt())
                .expiresAt(jpa.getExpiresAt())
                .build();
    }

    // ── AuthorizationOutboxMessage ──────────────────────────────────────────

    default AuthorizationOutboxJpaEntity outboxMessageToJpa(AuthorizationOutboxMessage msg) {
        return AuthorizationOutboxJpaEntity.builder()
                .id(msg.getId())
                .sagaId(msg.getSagaId())
                .createdAt(msg.getCreatedAt())
                .processedAt(msg.getProcessedAt())
                .type(msg.getType())
                .payload(msg.getPayload())
                .outboxStatus(msg.getOutboxStatus())
                .sagaStatus(msg.getSagaStatus())
                .version(msg.getVersion())
                .build();
    }

    default AuthorizationOutboxMessage jpaToOutboxMessage(AuthorizationOutboxJpaEntity jpa) {
        return AuthorizationOutboxMessage.builder()
                .id(jpa.getId())
                .sagaId(jpa.getSagaId())
                .createdAt(jpa.getCreatedAt())
                .processedAt(jpa.getProcessedAt())
                .type(jpa.getType())
                .payload(jpa.getPayload())
                .outboxStatus(jpa.getOutboxStatus())
                .sagaStatus(jpa.getSagaStatus())
                .version(jpa.getVersion())
                .build();
    }
}
