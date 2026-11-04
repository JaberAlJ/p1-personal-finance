# ADR-0010: Category Management and Lifecycle

- **Status:** Accepted
- **Date:** 2026-11-04
- **Milestone:** 4 — Financial Accounts and Categories

## Context

The application requires reusable income and expense categories for financial transaction classification.

Categories must belong to individual users and remain historically identifiable.

Category types must not change after creation because future transactions will depend on their classification.

## Decision

Introduce a dedicated Category domain entity.

Supported category types:

- `INCOME`
- `EXPENSE`

Supported category statuses:

- `ACTIVE`
- `INACTIVE`

Each category contains:

- UUID identifier.
- Immutable user identifier.
- Name.
- Category type.
- Status.
- Creation timestamp.
- Update timestamp.

## Category ownership

The authenticated user determines category ownership.

All retrieval and modification queries must be scoped by both category ID and authenticated user ID.

Cross-user resource access returns HTTP 404.

## Category uniqueness

An active category name must be unique per user and category type.

The same name may exist for both income and expense categories.

The uniqueness comparison is case-insensitive and ignores leading and trailing whitespace.

Database enforcement:

sql

```sql
CREATE UNIQUE INDEX uq_categories_active_name_type
ON categories (
    user_id,
    category_type,
    LOWER(BTRIM(name))
)
WHERE status = 'ACTIVE';
```

## Lifecycle

Categories are not physically deleted through the API.

Deactivation changes status to `INACTIVE`.

Inactive categories:

- Remain stored.
- Cannot be renamed.
- Cannot be reactivated through Milestone 4.
- Release their names for reuse within the same category type.

## Category type immutability

A category's type is established during creation.

It cannot be changed through the update API.

Only the category name can be updated while the category remains active.

## API

Base endpoint:

`/api/v1/categories`

Supported operations:

- Create category.
- List categories.
- Retrieve category.
- Update category name.
- Deactivate category.

## Consequences

### Positive

- Maintains income and expense classification.
- Preserves category history.
- Prevents cross-user access.
- Supports future transaction classification.
- Allows inactive category names to be reused.

### Trade-offs

- Category type corrections require a separate business process.
- Inactive categories cannot be restored through the initial API.

## Future considerations

Milestone 5 must validate that a transaction's category is active, belongs to the authenticated user, and has a type compatible with the transaction.