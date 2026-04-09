-- =============================================================================
-- Authorization Service - Database Schema
-- PostgreSQL 14
-- =============================================================================


DROP SCHEMA  IF EXISTS "auth" CASCADE;
CREATE SCHEMA IF NOT EXISTS "auth";

-- -----------------------------------------------------------------------------
-- USERS
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS "auth".users (
    id              uuid            NOT NULL,
    email           VARCHAR(255)    NOT NULL,
    password        VARCHAR(255)    NOT NULL,
    first_name      VARCHAR(100)    NOT NULL,
    last_name       VARCHAR(100)    NOT NULL,
    role            VARCHAR(50)     NOT NULL DEFAULT 'USER',
    enabled         BOOLEAN         NOT NULL DEFAULT TRUE,
    created_at      TIMESTAMP       NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP       NOT NULL DEFAULT NOW(),
    account_id      uuid            DEFAULT NULL,

    CONSTRAINT pk_users PRIMARY KEY (id),
    CONSTRAINT uq_users_email UNIQUE (email)
);

CREATE INDEX IF NOT EXISTS idx_users_email ON users(email);

-- -----------------------------------------------------------------------------
-- REFRESH TOKENS
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS "auth".refresh_tokens (
    id              UUID            NOT NULL DEFAULT gen_random_uuid(),
    token           VARCHAR(512)    NOT NULL,
    user_id         UUID            NOT NULL,
    expiry_date     TIMESTAMP       NOT NULL,
    created_at      TIMESTAMP       NOT NULL DEFAULT NOW(),

    CONSTRAINT pk_refresh_tokens PRIMARY KEY (id),
    CONSTRAINT uq_refresh_tokens_token UNIQUE (token),
    CONSTRAINT fk_refresh_tokens_user FOREIGN KEY (user_id)
        REFERENCES users(id) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_refresh_tokens_token   ON refresh_tokens(token);
CREATE INDEX IF NOT EXISTS idx_refresh_tokens_user_id ON refresh_tokens(user_id);

-- -----------------------------------------------------------------------------
-- REVOKED TOKENS (JWT Blacklist)
-- Stores the JTI (JWT ID) of revoked access tokens until their natural expiry
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS "auth".revoked_tokens (
    id              UUID            NOT NULL DEFAULT gen_random_uuid(),
    jti             VARCHAR(255)    NOT NULL,
    user_id         UUID            NOT NULL,
    revoked_at      TIMESTAMP       NOT NULL DEFAULT NOW(),
    expires_at      TIMESTAMP       NOT NULL,

    CONSTRAINT pk_revoked_tokens PRIMARY KEY (id),
    CONSTRAINT uq_revoked_tokens_jti UNIQUE (jti),
    CONSTRAINT fk_revoked_tokens_user FOREIGN KEY (user_id)
        REFERENCES users(id) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_revoked_tokens_jti       ON revoked_tokens(jti);
CREATE INDEX IF NOT EXISTS idx_revoked_tokens_expires_at ON revoked_tokens(expires_at);

-- -----------------------------------------------------------------------------
-- AUTHORIZATION OUTBOX
-- Stores domain events pending publication to Kafka (Outbox Pattern)
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS "auth".authorization_outbox (
    id                  UUID            NOT NULL DEFAULT gen_random_uuid(),
    saga_id             UUID            NOT NULL,
    created_at          TIMESTAMP       NOT NULL DEFAULT NOW(),
    processed_at        TIMESTAMP,
    type                VARCHAR(100)    NOT NULL,
    payload             TEXT            NOT NULL,
    outbox_status       VARCHAR(50)     NOT NULL DEFAULT 'STARTED',
    saga_status         VARCHAR(50)     NOT NULL DEFAULT 'STARTED',
    version             INTEGER         NOT NULL DEFAULT 0,

    CONSTRAINT pk_authorization_outbox PRIMARY KEY (id)
);

CREATE INDEX IF NOT EXISTS idx_outbox_status    ON authorization_outbox(outbox_status);
CREATE INDEX IF NOT EXISTS idx_outbox_saga_id   ON authorization_outbox(saga_id);
CREATE INDEX IF NOT EXISTS idx_outbox_type      ON authorization_outbox(type);
