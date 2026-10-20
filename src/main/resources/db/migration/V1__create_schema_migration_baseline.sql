-- Milestone 2 baseline only. Business tables will be introduced in later milestones.
-- This migration verifies Flyway is wired to PostgreSQL and establishes a migration history.
CREATE TABLE IF NOT EXISTS schema_migration_baseline
(
    id
    SMALLINT
    PRIMARY
    KEY,
    baseline_name
    VARCHAR
(
    100
) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT ck_schema_migration_baseline_singleton CHECK
(
    id =
    1
)
    );

INSERT INTO schema_migration_baseline (id, baseline_name)
VALUES (1, 'p1-personal-finance-schema-baseline') ON CONFLICT (id) DO NOTHING;