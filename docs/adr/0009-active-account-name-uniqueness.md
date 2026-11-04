# ADR-0009: Active Account Name Uniqueness

- **Status:** Accepted
- **Date:** 2026-11-04
- **Milestone:** 4 — Financial Accounts and Categories

## Context

Users may create multiple financial accounts, but two active accounts belonging to the same user must not share the same normalized name.

Archived accounts must release their names so users can create replacement accounts.

The rule must remain correct under concurrent requests.

## Decision

Enforce active account-name uniqueness at two levels:

1. Application-level validation.
2. PostgreSQL partial unique index.

Account names are normalized by trimming leading and trailing whitespace.

Comparisons are case-insensitive using PostgreSQL `LOWER()`.

## Database constraint

sql

```sql
CREATE UNIQUE INDEX uq_financial_accounts_active_name
ON financial_accounts (
    user_id,
    LOWER(BTRIM(name))
)
WHERE status = 'ACTIVE';
```

The database index is authoritative.

Application-level validation exists to provide understandable API errors.

## Approved behavior

| User | Name | Status | Result |
| --- | --- | --- | --- |
| A | Savings | ACTIVE | Allowed |
| A | savings | ACTIVE | Rejected |
| A | Savings | ARCHIVED | Allowed |
| A | Savings | ACTIVE, after archiving previous account | Allowed |
| B | Savings | ACTIVE | Allowed |

## Error handling

Duplicate active account names return:

`409 Conflict`

The application must identify the specific PostgreSQL uniqueness constraint rather than treating every database integrity violation as a duplicate-name error.

## Concurrency

Concurrent account creation must rely on the database constraint for correctness.

Exactly one competing request may successfully create an active account with the same normalized name for a given user.

The losing request must receive HTTP 409.

## Consequences

### Positive

- Prevents duplicate active accounts.
- Allows archived account names to be reused.
- Isolates uniqueness between users.
- Protects against race conditions that application validation alone cannot prevent.

### Trade-offs

- Uses a PostgreSQL-specific partial unique index.
- Requires PostgreSQL-backed integration tests.
- Application normalization and database normalization must remain consistent.

## Future considerations

If account naming expands to support strict internationalized case equivalence, review PostgreSQL collation and Unicode case-folding behavior.