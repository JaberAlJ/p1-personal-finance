# ADR 0001: Use a modular monolith

- **Status:** Accepted
- **Date:** 2026-10-16

## Context

The first release needs cohesive personal-finance capabilities with strong transactional consistency, low operational overhead, and a straightforward local development workflow.

## Decision

Build one Spring Boot application organized into modules and layers. Keep domain rules independent of HTTP concerns and persistence details where practical. Do not introduce microservices.

## Consequences

- Transfers and other financial operations can use a single database transaction.
- Local setup and deployment remain simple.
- Module boundaries must be maintained deliberately as the application grows.
