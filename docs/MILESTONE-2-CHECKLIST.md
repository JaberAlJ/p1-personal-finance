# Milestone 2 — PostgreSQL and Flyway

## Scope

Wire Flyway into the application, apply a minimal technical baseline migration, and verify that application startup runs migrations against PostgreSQL. Financial domain tables are intentionally deferred.

## Checklist

- [x] Add Flyway PostgreSQL database module
- [x] Configure migration location and Hibernate schema behavior explicitly
- [x] Add versioned baseline migration
- [x] Add architecture decision record
- [x] Add migration configuration test assertions
- [x] Run `mvn test`
- [x] Start against a fresh empty local database and confirm migration succeeds
- [x] Confirm `flyway_schema_history` shows V1 as successful
- [x] Restart app and confirm migration is not reapplied
- [x] Confirm database connectivity and `/actuator/health` remain healthy

## Expected database objects

- `flyway_schema_history` — maintained by Flyway
- `schema_migration_baseline` — technical sentinel table from V1

No users, accounts, categories, transactions, transfers, budgets, recurring rules, or audit domain tables are created in this milestone.