# ADR-0011: Monetary Precision and Opening Balances

- **Status:** Accepted
- **Date:** 2026-11-04
- **Milestone:** 4 — Financial Accounts and Categories

## Context

The application must store financial amounts accurately without introducing binary floating-point rounding errors.

Financial accounts require opening balances that may be positive, zero, or negative.

Future transactions will contribute to calculated account balances.

## Decision

Use Java `BigDecimal` for monetary calculations and PostgreSQL `NUMERIC(19,4)` for monetary persistence.

Opening balances support:

- Positive values.
- Zero.
- Negative values.

API monetary inputs must contain no more than four fractional digits.

Excess precision is rejected rather than silently rounded.

## Database representation

sql

```sql
opening_balance NUMERIC(19,4) NOT NULL DEFAULT 0
```

## Java representation

java

```java
private BigDecimal openingBalance;
```

DTO validation uses:

java

```java
@Digits(integer = 15, fraction = 4)
BigDecimal openingBalance
```

Service-level validation must also enforce the approved precision rules.

## Balance calculation

For Milestone 4:

text

```text
Current Balance = Opening Balance
```

The future balance calculation is:

$$
Balance =
OpeningBalance
+ Income
- Expenses
+ IncomingTransfers
- OutgoingTransfers
  $$

Transactions and transfers will be introduced in subsequent milestones.

## Opening balance modification

Opening balances may be corrected while an account is active during Milestone 4.

Once financial transactions exist, opening balance modification must be restricted to prevent historical financial inconsistencies.

## Consequences

### Positive

- Avoids binary floating-point inaccuracies.
- Establishes a consistent monetary representation.
- Supports negative opening balances.
- Provides four-decimal precision for future financial operations.

### Trade-offs

- Monetary precision must be validated at API boundaries.
- All future financial calculations must consistently use BigDecimal.
- Database and Java precision rules must remain aligned.

## Future considerations

Milestone 5 must define transaction precision, aggregation behavior, and rounding policies.

No monetary calculation should silently convert amounts to Java float or double.