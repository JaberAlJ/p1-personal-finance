# Milestone 4 — Implementation Checklist

**Project:** Personal Finance & Budget Engine

**Milestone:** Financial Accounts and Categories

**Status:** Implementation authorized

**Previous milestone:** Milestone 3 — Authentication and User Management

**Technology:** Java 21, Spring Boot 3.5, Maven, PostgreSQL, Flyway, Spring Data JPA, Spring Security

---

## 1\. Milestone objectives

- [x] Implement financial account management.
- [x] Implement income and expense category management.
- [x] Enforce authenticated user ownership.
- [x] Enforce active account-name uniqueness.
- [x] Enforce active category-name uniqueness.
- [x] Introduce opening balance persistence.
- [x] Prevent unsupported currency changes.
- [x] Preserve all Milestone 3 functionality.
- [x] Maintain session authentication and CSRF protection.

## 2\. Implementation safeguards

- [x] Preserve the existing modular monolith architecture.
- [x] Preserve the existing Java root package.
- [x] Preserve existing authentication and registration.
- [x] Preserve the existing users table.
- [x] Do not modify applied Flyway migrations.
- [x] Use the next available Flyway migration versions.
- [x] Preserve Docker Compose configuration.
- [x] Preserve existing exception handling.
- [x] Preserve all existing automated tests.
- [x] Use DTOs instead of exposing JPA entities.
- [x] Never trust client-supplied user IDs.

## 3\. Database migrations

### Financial accounts

- [x] Create the financial accounts migration.
- [x] Add UUID primary key.
- [x] Add user ownership foreign key.
- [x] Add account name.
- [x] Add account type.
- [x] Add `NUMERIC(19,4)` opening balance.
- [x] Add account status.
- [x] Add creation and update timestamps.
- [x] Add name validation constraint.
- [x] Add account type constraint.
- [x] Add account status constraint.
- [x] Add user ownership index.
- [x] Add partial unique active-name index.

### Categories

- [x] Create the categories migration.
- [x] Add UUID primary key.
- [x] Add user ownership foreign key.
- [x] Add category name.
- [x] Add category type.
- [x] Add category status.
- [x] Add creation and update timestamps.
- [x] Add name validation constraint.
- [x] Add category type constraint.
- [x] Add category status constraint.
- [x] Add user ownership index.
- [x] Add partial unique active-name/type index.

## 4\. Account domain

- [x] Create `AccountType`.
- [x] Create `AccountStatus`.
- [x] Create `FinancialAccount`.
- [x] Implement immutable account ownership.
- [x] Implement opening balance.
- [x] Implement account updates.
- [x] Implement account archiving.
- [x] Implement entity timestamps.

Supported account types:

- [x] CASH
- [x] BANK
- [x] SAVINGS

Supported account statuses:

- [x] ACTIVE
- [x] ARCHIVED

## 5\. Category domain

- [x] Create `CategoryType`.
- [x] Create `CategoryStatus`.
- [x] Create `Category`.
- [x] Implement immutable category ownership.
- [x] Implement immutable category type.
- [x] Implement category renaming.
- [x] Implement category deactivation.
- [x] Implement entity timestamps.

Supported category types:

- [x] INCOME
- [x] EXPENSE

Supported category statuses:

- [x] ACTIVE
- [x] INACTIVE

## 6\. Repositories

- [x] Create `FinancialAccountRepository`.
- [x] Create `CategoryRepository`.
- [x] Add owner-scoped resource retrieval.
- [x] Add owner-scoped listing.
- [x] Add duplicate-name existence checks.
- [x] Add account existence check for currency restrictions.
- [x] Preserve database-level uniqueness as the authoritative constraint.

## 7\. DTOs and validation

### Account DTOs

- [x] `CreateAccountRequest`
- [x] `UpdateAccountRequest`
- [x] `AccountResponse`
- [x] `AccountBalanceResponse`

### Category DTOs

- [x] `CreateCategoryRequest`
- [x] `UpdateCategoryRequest`
- [x] `CategoryResponse`

### Validation

- [x] Account names are nonblank.
- [x] Account names do not exceed 100 characters.
- [x] Category names are nonblank.
- [x] Category names do not exceed 80 characters.
- [x] Account types are valid.
- [x] Category types are valid.
- [x] Opening balances are required on creation.
- [x] Monetary values support no more than four fractional digits.
- [x] Excess monetary precision is rejected.
- [x] Empty update requests are rejected.
- [x] Invalid JSON produces HTTP 400.

## 8\. Exception handling

- [x] Add `ResourceNotFoundException`.
- [x] Add `DuplicateResourceException`.
- [x] Add `InvalidResourceStateException`.
- [x] Extend the existing API exception handler.
- [x] Preserve existing Milestone 3 exception mappings.
- [x] Return 404 for inaccessible resources.
- [x] Return 409 for duplicate active names.
- [x] Return 409 for invalid resource lifecycle operations.
- [x] Translate only the relevant unique constraint violations.
- [x] Avoid exposing database implementation details.

## 9\. Account services

- [x] Implement account creation.
- [x] Implement account listing.
- [x] Implement account retrieval.
- [x] Implement partial updates.
- [x] Implement opening balance retrieval.
- [x] Implement account archiving.
- [x] Enforce account ownership.
- [x] Enforce active account-name uniqueness.
- [x] Normalize names before persistence.
- [x] Reject updates to archived accounts.
- [x] Allow archived account names to be reused.
- [x] Implement database constraint exception translation.
- [x] Implement the user-row locking protocol for account creation.

## 10\. Category services

- [x] Implement category creation.
- [x] Implement category listing.
- [x] Implement category retrieval.
- [x] Implement category renaming.
- [x] Implement category deactivation.
- [x] Enforce category ownership.
- [x] Enforce active category-name/type uniqueness.
- [x] Preserve category type immutability.
- [x] Reject updates to inactive categories.
- [x] Allow inactive category names to be reused.
- [x] Implement database constraint exception translation.

## 11\. REST controllers

### Accounts

- [x] `POST /api/v1/accounts`
- [x] `GET /api/v1/accounts`
- [x] `GET /api/v1/accounts/{id}`
- [x] `PATCH /api/v1/accounts/{id}`
- [x] `GET /api/v1/accounts/{id}/balance`
- [x] `POST /api/v1/accounts/{id}/archive`

### Categories

- [x] `POST /api/v1/categories`
- [x] `GET /api/v1/categories`
- [x] `GET /api/v1/categories/{id}`
- [x] `PATCH /api/v1/categories/{id}`
- [x] `POST /api/v1/categories/{id}/deactivate`

## 12\. Currency consistency

- [x] Add owner-scoped account existence query.
- [x] Prevent currency changes after account creation.
- [x] Permit currency changes for users without accounts.
- [x] Ensure archived accounts still prevent currency changes.
- [x] Add pessimistic user-row locking.
- [x] Apply the same locking protocol to account creation and currency changes.
- [x] Preserve existing profile update behavior for unrelated fields.

## 13\. Automated tests

### Account unit tests

- [x] Successful account creation.
- [x] Duplicate active account rejection.
- [x] Excessive monetary precision rejection.
- [x] Cross-user account retrieval rejection.
- [x] Archived account update rejection.
- [x] Account archiving.

### Category unit tests

- [x] Successful category creation.
- [x] Duplicate active category rejection.
- [x] Cross-user category retrieval rejection.
- [x] Category deactivation.
- [x] Inactive category update rejection.

### PostgreSQL integration tests

- [x] Duplicate active account names rejected.
- [x] Archived account names reusable.
- [x] Duplicate active category names rejected.
- [x] Same category name allowed for different types.
- [x] Inactive category names reusable.
- [x] Flyway migrations execute successfully.

### Security regression tests

- [x] Unauthenticated account access rejected.
- [x] Unauthenticated category access rejected.
- [x] Missing CSRF token rejected.
- [x] Invalid CSRF token rejected.
- [x] Cross-user account retrieval rejected.
- [x] Cross-user account updates rejected.
- [x] Cross-user balance retrieval rejected.
- [x] Cross-user archiving rejected.
- [x] Cross-user category retrieval rejected.
- [x] Cross-user category updates rejected.
- [x] Cross-user category deactivation rejected.
- [x] Currency restrictions enforced.

### Concurrency tests

- [x] Simultaneous duplicate account creation.
- [x] Simultaneous duplicate category creation.
- [x] Only one competing duplicate account request succeeds.
- [x] Losing account request returns HTTP 409.
- [x] Currency update and account creation preserve the locking invariant.

## 14\. Build and deployment verification

- [x] `mvn clean compile` succeeds.
- [x] `mvn clean test` succeeds.
- [x] Existing Milestone 3 tests pass.
- [x] New unit tests pass.
- [x] PostgreSQL Testcontainers tests pass.
- [x] Docker PostgreSQL starts successfully.
- [x] Flyway applies all migrations.
- [x] Hibernate validates the schema.
- [x] Spring Boot starts successfully.
- [x] Account API smoke tests pass.
- [x] Category API smoke tests pass.
- [x] Security regression tests pass.
- [x] `/actuator/health` returns HTTP 200.

## 15\. Acceptance criteria

Milestone 4 is complete only when:

- [x] All required database migrations have succeeded.
- [x] All account operations work.
- [x] All category operations work.
- [x] Ownership isolation is verified.
- [x] Database uniqueness is verified against PostgreSQL.
- [x] Currency consistency is enforced.
- [x] Session authentication remains functional.
- [x] CSRF protection remains functional.
- [x] Existing Milestone 3 tests remain green.
- [x] New Milestone 4 tests pass.
- [x] Concurrent duplicate creation is verified.
- [x] The Maven build reports `BUILD SUCCESS`.

---

## Milestone completion

**Final status:** Pending verification

**Build result:** \_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_

**Unit test result:** \_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_

**Integration test result:** \_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_

**Security regression result:** \_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_

**Verified by:** \_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_

**Verification date:** \_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_

## Next milestone

**Milestone 5 — Income and Expense Transactions**

Planned capabilities:

- Transaction creation and retrieval.
- Account ownership validation.
- Category ownership and type validation.
- Income and expense transaction classification.
- Transaction-aware balance calculations.
- Transaction voiding rules.
- Monthly income and expense summaries.

Milestone 5 must not begin until Milestone 4 acceptance criteria have been satisfied.