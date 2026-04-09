-- =============================================================================
-- Account Service - Database Schema
-- PostgreSQL 14+
-- =============================================================================
DROP SCHEMA IF EXISTS "account" CASCADE;
CREATE SCHEMA IF NOT EXISTS "account";

-- -----------------------------------------------------------------------------
-- ACCOUNTS
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS "account".accounts (
    id              UUID            NOT NULL DEFAULT gen_random_uuid(),
    user_id         UUID            NOT NULL,
    balance         DECIMAL(19,2)   NOT NULL DEFAULT 0,
    status          VARCHAR(50)     NOT NULL DEFAULT 'ACTIVE',
    created_at      TIMESTAMP       NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP       NOT NULL DEFAULT NOW(),

    CONSTRAINT pk_accounts PRIMARY KEY (id)
);

CREATE INDEX IF NOT EXISTS idx_accounts_user_id ON "account".accounts(user_id);

-- -----------------------------------------------------------------------------
-- BALANCE RESERVATIONS
-- Tracks balance holds for in-flight transfers (Saga pattern)
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS "account".balance_reservations (
    id              UUID            NOT NULL DEFAULT gen_random_uuid(),
    account_id      UUID            NOT NULL,
    transfer_id     UUID            NOT NULL,
    amount          DECIMAL(19,2)   NOT NULL,
    status          VARCHAR(50)     NOT NULL DEFAULT 'PENDING',
    created_at      TIMESTAMP       NOT NULL DEFAULT NOW(),

    CONSTRAINT pk_balance_reservations PRIMARY KEY (id),
    CONSTRAINT fk_balance_reservations_account FOREIGN KEY (account_id)
        REFERENCES "account".accounts(id) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_reservations_account_id  ON "account".balance_reservations(account_id);
CREATE INDEX IF NOT EXISTS idx_reservations_transfer_id ON "account".balance_reservations(transfer_id);
CREATE INDEX IF NOT EXISTS idx_reservations_status      ON "account".balance_reservations(status);

-- -----------------------------------------------------------------------------
-- ACCOUNT OUTBOX
-- Stores domain events pending publication to Kafka (Outbox Pattern)
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS "account".account_outbox (
    id              UUID            NOT NULL DEFAULT gen_random_uuid(),
    saga_id         UUID            NOT NULL,
    created_at      TIMESTAMP       NOT NULL DEFAULT NOW(),
    processed_at    TIMESTAMP,
    type            VARCHAR(100)    NOT NULL,
    payload         TEXT            NOT NULL,
    outbox_status   VARCHAR(50)     NOT NULL DEFAULT 'STARTED',
    saga_status     VARCHAR(50)     NOT NULL DEFAULT 'STARTED',
    version         INTEGER         NOT NULL DEFAULT 0,

    CONSTRAINT pk_account_outbox PRIMARY KEY (id)
);

CREATE INDEX IF NOT EXISTS idx_account_outbox_status  ON "account".account_outbox(outbox_status);
CREATE INDEX IF NOT EXISTS idx_account_outbox_saga_id ON "account".account_outbox(saga_id);
CREATE INDEX IF NOT EXISTS idx_account_outbox_type    ON "account".account_outbox(type);

CREATE TABLE IF NOT EXISTS "account".users (
    id              uuid            NOT NULL,
    email           VARCHAR(255)    NOT NULL,
    first_name      VARCHAR(100)    NOT NULL,
    last_name       VARCHAR(100)    NOT NULL,

    CONSTRAINT pk_users PRIMARY KEY (id),
    CONSTRAINT uq_users_email UNIQUE (email)
);
