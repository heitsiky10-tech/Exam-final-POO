

CREATE TABLE IF NOT EXISTS account (
    id           VARCHAR(64) PRIMARY KEY,
    account_type VARCHAR(20) NOT NULL CHECK (account_type IN ('STANDARD', 'PREMIUM', 'GOLD'))
);

CREATE TABLE IF NOT EXISTS transaction (
    id               VARCHAR(64) PRIMARY KEY,
    created_at       TIMESTAMP NOT NULL DEFAULT now(),
    transaction_type VARCHAR(10) NOT NULL CHECK (transaction_type IN ('IN', 'OUT')),
    amount           NUMERIC(15, 2) NOT NULL,
    reason           VARCHAR(255),
    id_account       VARCHAR(64) NOT NULL REFERENCES account(id) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_transaction_id_account ON transaction(id_account);
