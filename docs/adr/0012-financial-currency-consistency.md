# ADR-0012: Financial Currency Consistency

- **Status:** Accepted
- **Date:** 2026-11-04
- **Milestone:** 4 — Financial Accounts and Categories

## Context

The application stores a default currency in each user's profile.

Financial accounts and future transactions depend on this currency.

Changing the user's currency after financial accounts have been created could result in ambiguous historical monetary values.

A simple account-existence check is insufficient when account creation and profile updates occur concurrently.

## Decision

Prevent a user from changing their currency once a financial account has been created.

This restriction applies even when all accounts have subsequently been archived.

Users without any financial accounts may change their currency.

## Concurrency protection

Account creation and profile currency updates must acquire a pessimistic write lock on the same user database row before performing their respective checks.

The user repository provides:

java

```java
@Lock(LockModeType.PESSIMISTIC_WRITE)
@Query("select u from User u where u.id = :id")
Optional<User> findByIdForUpdate(@Param("id") UUID id);
```

Account creation and currency updates must use this locking protocol.

The lock must be acquired inside the existing transaction.

## Currency update behavior

When a currency change is requested:

1. Normalize the requested currency.
2. Lock the authenticated user's database row.
3. Compare the requested currency with the existing currency.
4. If unchanged, allow the request.
5. If changed and any financial account exists, reject the request.
6. Otherwise, permit the update.

An archived account still prevents currency changes.

## Error handling

An unsupported currency change returns HTTP 400 through the existing profile-update exception handling.

## Consequences

### Positive

- Protects financial data from ambiguous currency changes.
- Preserves historical account interpretation.
- Prevents the race condition between account creation and currency modification.
- Establishes a locking convention for future financial operations.

### Trade-offs

- Currency cannot be changed after account creation.
- Financial operations may contend for locks on the same user's database row.
- All future operations affecting this invariant must follow the locking protocol.

## Future considerations

If multi-currency accounts are introduced, currency must become an explicit property of the relevant financial entities.

A future migration and currency-conversion policy will be required rather than simply changing the user's profile currency.