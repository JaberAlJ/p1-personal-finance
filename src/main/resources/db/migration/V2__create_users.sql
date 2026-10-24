CREATE TABLE users
(
    id            UUID PRIMARY KEY,

    email         VARCHAR(254) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,

    currency_code VARCHAR(3)   NOT NULL,
    status        VARCHAR(20)  NOT NULL DEFAULT 'ACTIVE',

    created_at    TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at    TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT uq_users_email UNIQUE (email),

    CONSTRAINT ck_users_email_normalized
        CHECK (email = LOWER(BTRIM(email))),

    CONSTRAINT ck_users_currency_code
        CHECK (currency_code ~ '^[A-Z]{3}$'),

    CONSTRAINT ck_users_status
        CHECK (status IN ('ACTIVE', 'DISABLED'))
);