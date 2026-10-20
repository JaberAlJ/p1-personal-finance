# ADR 0004: Manage schema with Flyway migrations

- **Status:** Accepted
- **Date:** 2026-10-16

## Context

Database schema changes must be reviewable, repeatable, and consistent between local development, automated tests, and later deployment environments.

## Decision

Use Flyway versioned SQL migrations as the source of truth for schema changes. Enable Flyway at application startup. Do not use Hibernate schema creation or mutation as a substitute for migrations.

## Consequences

- Applied migrations are immutable; follow-up changes use a new migration.
- The migration history table records applied versions and checksums.
- The initial migration establishes a technical baseline only. Domain tables will be added in subsequent milestones.