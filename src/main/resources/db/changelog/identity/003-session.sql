--liquibase formatted: sql

--changeset rusmar21:create-session-table dbms:postgresql runInTransaction:true

CREATE TABLE IF NOT EXISTS identity.session
(
    id                  BIGINT      GENERATED ALWAYS AS IDENTITY,
    account_id          BIGINT      NOT NULL,
    refresh_token_hash  TEXT        NOT NULL,
    device_id           UUID        NOT NULL,
    created_at          TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    expires_at          TIMESTAMPTZ NOT NULL,
    revoked_at          TIMESTAMPTZ,

    CONSTRAINT pk_session
        PRIMARY KEY (id),

    CONSTRAINT fk_session_account
        FOREIGN KEY (account_id)
            REFERENCES identity.account(id)
);

CREATE UNIQUE INDEX session_refresh_token_hash_idx
    ON identity.session(refresh_token_hash);

CREATE UNIQUE INDEX session_account_id_idx
    ON identity.session(account_id);

CREATE UNIQUE INDEX session_account_device_idx
    ON identity.session (account_id, device_id)
    WHERE revoked_at IS NULL;