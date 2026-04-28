DROP SCHEMA IF EXISTS "transfer" CASCADE;
CREATE SCHEMA IF NOT EXISTS "transfer";

-- Creamos la tabla
CREATE TABLE "transfer".transfers
(
    id              UUID                     NOT NULL DEFAULT gen_random_uuid(),
    from_account_id UUID                     NOT NULL,
    to_account_id   UUID                     NOT NULL,
    amount          NUMERIC(19, 2),
    status          VARCHAR(50)              NOT NULL,
    created_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT pk_transfers PRIMARY KEY (id)
);


CREATE TABLE IF NOT EXISTS "transfer".transfer_outbox
(
    id            UUID         NOT NULL DEFAULT gen_random_uuid(),
    saga_id       UUID         NOT NULL,
    created_at    TIMESTAMP    NOT NULL DEFAULT NOW(),
    processed_at  TIMESTAMP,
    type          VARCHAR(100) NOT NULL,
    payload       TEXT         NOT NULL,
    outbox_status VARCHAR(50)  NOT NULL DEFAULT 'STARTED',
    saga_status   VARCHAR(50)  NOT NULL DEFAULT 'STARTED',
    version       INTEGER      NOT NULL DEFAULT 0,

    CONSTRAINT pk_account_outbox PRIMARY KEY (id)
);

CREATE INDEX IF NOT EXISTS idx_account_outbox_status ON "transfer".transfer_outbox (outbox_status);
CREATE INDEX IF NOT EXISTS idx_account_outbox_saga_id ON "transfer".transfer_outbox (saga_id);
CREATE INDEX IF NOT EXISTS idx_account_outbox_type ON "transfer".transfer_outbox (type);