CREATE TABLE categories
(
    id            UUID PRIMARY KEY,

    user_id       UUID        NOT NULL,

    name          VARCHAR(80) NOT NULL,

    category_type VARCHAR(20) NOT NULL,

    status        VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',

    created_at    TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    updated_at    TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_categories_user
        FOREIGN KEY (user_id)
            REFERENCES users (id),

    CONSTRAINT ck_categories_name
        CHECK (
            LENGTH(BTRIM(name)) > 0
                AND name = BTRIM(name)
            ),

    CONSTRAINT ck_categories_type
        CHECK (
            category_type IN ('INCOME', 'EXPENSE')
            ),

    CONSTRAINT ck_categories_status
        CHECK (
            status IN ('ACTIVE', 'INACTIVE')
            )
);

CREATE INDEX idx_categories_user_id
    ON categories (user_id);

-- Allow a name to exist once per type among active
-- categories belonging to the same user.
CREATE UNIQUE INDEX uq_categories_active_name_type
    ON categories (
                   user_id,
                   category_type,
                   LOWER(BTRIM(name))
        ) WHERE status = 'ACTIVE';