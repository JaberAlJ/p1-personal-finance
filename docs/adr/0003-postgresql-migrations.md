# ADR 0003: Use PostgreSQL and versioned schema migrations

- **Status:** Accepted
- **Date:** 2026-10-16

## Context

Financial data requires durable storage, relational integrity, and repeatable database setup across development, tests, and later deployment environments.

## Decision

Use PostgreSQL as the relational database. Introduce Flyway for versioned schema migrations in the database-schema milestone. Hibernate/JPA must not independently mutate the shared schema.

## Consequences

- Schema changes are reviewed and applied as migration files.
- Database constraints complement application-level validation.
- Tests should exercise important persistence behavior against PostgreSQL, preferably with Testcontainers as integration tests are added.
