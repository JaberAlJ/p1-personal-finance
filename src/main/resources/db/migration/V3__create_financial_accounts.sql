CREATE TABLE financial_accounts (
                                    id UUID PRIMARY KEY,

                                    user_id UUID NOT NULL,

                                    name VARCHAR(100) NOT NULL,

                                    account_type VARCHAR(30) NOT NULL,

                                    opening_balance NUMERIC(19,4) NOT NULL DEFAULT 0,

                                    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',

                                    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

                                    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

                                    CONSTRAINT fk_financial_accounts_user
                                        FOREIGN KEY (user_id)
                                            REFERENCES users(id),

                                    CONSTRAINT ck_financial_accounts_name
                                        CHECK (
                                            LENGTH(BTRIM(name)) > 0
                                                AND name = BTRIM(name)
                                            ),

                                    CONSTRAINT ck_financial_accounts_type
                                        CHECK (
                                            account_type IN ('CASH', 'BANK', 'SAVINGS')
                                            ),

                                    CONSTRAINT ck_financial_accounts_status
                                        CHECK (
                                            status IN ('ACTIVE', 'ARCHIVED')
                                            )
);

-- Support owner-scoped account queries.
CREATE INDEX idx_financial_accounts_user_id
    ON financial_accounts(user_id);

-- Enforce unique active account names per user.
-- Archived accounts are excluded from this index.
CREATE UNIQUE INDEX uq_financial_accounts_active_name
    ON financial_accounts (
                           user_id,
                           LOWER(BTRIM(name))
        )
    WHERE status = 'ACTIVE';