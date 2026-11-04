# ADR-0008: Financial Account Management

- **Status:** Accepted
- **Date:** 2026-11-04
- **Milestone:** 4 — Financial Accounts and Categories

## Context

The Personal Finance & Budget Engine requires users to manage multiple financial accounts.

Each account must belong to exactly one authenticated user. Accounts must support opening balances, account types, and lifecycle management.

Financial accounts will eventually be associated with income, expense, and transfer transactions.

## Decision

Implement financial accounts as a dedicated domain entity using Spring Data JPA and PostgreSQL.

Supported account types:

- `CASH`
- `BANK`
- `SAVINGS`

Supported account statuses:

- `ACTIVE`
- `ARCHIVED`

Each account contains:

- UUID identifier.
- Immutable owner identifier.
- Name.
- Account type.
- Opening balance.
- Status.
- Creation timestamp.
- Update timestamp.

## Ownership

The account owner is derived exclusively from the authenticated server-side session.

Client-supplied user identifiers must never determine ownership.

All resource retrieval and modification operations must use owner-scoped repository queries.

Resources belonging to other users must return HTTP 404.

## Lifecycle

Accounts are never physically deleted through the API.

Archiving changes the account status to `ARCHIVED`.

Archived accounts:

- Remain stored in PostgreSQL.
- Cannot be edited.
- Cannot be reactivated through Milestone 4.
- Release their names for reuse by the same user.

## API

Base endpoint:

`/api/v1/accounts`

Supported operations:

- Create account.
- List accounts.
- Retrieve account.
- Partially update account.
- Retrieve account balance.
- Archive account.

## Consequences

### Positive

- Supports multiple financial accounts per user.
- Preserves historical account records.
- Establishes ownership boundaries.
- Provides a foundation for future transactions and transfers.
- Separates account lifecycle from physical deletion.

### Trade-offs

- Archived records remain in the database.
- Future milestones must respect archived-account restrictions.
- Opening balance corrections must be restricted once financial activity exists.

## Future considerations

Milestone 5 must introduce transaction-aware account balance calculations.

The opening balance must remain the initial balance component rather than being continuously overwritten by transaction activity.