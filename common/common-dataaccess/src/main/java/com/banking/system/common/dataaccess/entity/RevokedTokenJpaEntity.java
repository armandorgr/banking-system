package com.banking.system.common.dataaccess.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.ZonedDateTime;
import java.util.UUID;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "revoked_tokens",schema = "auth")
public class RevokedTokenJpaEntity {

    @Id
    @Column(columnDefinition = "uuid", updatable = false, nullable = false)
    private UUID id;

    @Column(nullable = false, unique = true, length = 255)
    private String jti;

    @Column(name = "user_id", nullable = false, columnDefinition = "uuid")
    private UUID userId;

    @Column(name = "revoked_at", nullable = false)
    private ZonedDateTime revokedAt;

    @Column(name = "expires_at", nullable = false)
    private ZonedDateTime expiresAt;
}
