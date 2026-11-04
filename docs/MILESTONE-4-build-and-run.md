# Milestone 4 — Build and Run Guide

**Project:** Personal Finance & Budget Engine

**Milestone:** 4 — Financial Accounts and Categories

**Technology:** Java 21, Spring Boot 3.5, Maven, PostgreSQL, Flyway, Spring Data JPA, Spring Security

**Previous milestone:** Milestone 3 — Authentication and User Management

---

# 1\. Prerequisites

Before starting, verify that the following tools are installed:

| Dependency     | Requirement                     |
|----------------|---------------------------------|
| Java           | 21                              |
| Maven          | Project-supported version       |
| Docker         | Installed and running           |
| Docker Compose | Available                       |
| PostgreSQL     | Through existing Docker Compose |
| curl           | Available                       |
| jq             | Available                       |

Verify Java:

bash

```bash
java -version
```

Verify Maven:

bash

```bash
mvn -version
```

Verify Docker:

bash

```bash
docker --version
docker compose version
```

All commands should be executed from the project root unless otherwise specified.

# 2\. Build and application verification

## 2.1 Verify project configuration

Before building, inspect the following files:

text

```text
pom.xml
docker-compose.yml
src/main/resources/application.yml
src/main/resources/application.properties
```

Verify:

- Java 21 is configured.
- Spring Boot 3.5 dependencies are available.
- PostgreSQL JDBC driver is configured.
- Flyway dependencies are present.
- Spring Data JPA is configured.
- Hibernate uses schema validation rather than automatic schema updates.
- Existing session authentication is preserved.
- CSRF protection remains enabled.

The PostgreSQL driver must be available at compile time if application code directly references PostgreSQL classes.

## 2.2 Compile the application

Run:

bash

```bash
mvn clean compile
```

Expected result:

text

```text
BUILD SUCCESS
```

If compilation fails, inspect:

- Missing imports.
- Incorrect package declarations.
- Incorrect repository method names.
- Constructor dependency changes in `UserService`.
- PostgreSQL dependency scope.
- Missing exception-handler imports.
- Incorrect JPA entity mappings.

Do not continue to application startup until compilation succeeds.

## 2.3 Run unit tests

Execute:

bash

```bash
mvn clean test
```

Verify that:

- Existing Milestone 3 tests pass.
- Account service tests pass.
- Category service tests pass.
- Existing registration tests pass.
- Existing login and logout tests pass.
- Existing CSRF tests pass.
- Existing profile update tests pass.

If existing tests instantiate `UserService` directly, update their constructor arguments to include a mocked `FinancialAccountRepository`.

## 2.4 Run PostgreSQL integration tests

Ensure Docker is running.

Execute:

bash

```bash
mvn -Dtest=FinancialAccountRepositoryIntegrationTests,CategoryRepositoryIntegrationTests test
```

These tests use PostgreSQL through Testcontainers.

They verify:

- Duplicate active account names are rejected.
- Archived account names can be reused.
- Duplicate active category names are rejected.
- Identical category names are permitted across different category types.
- Inactive category names can be reused.

The tests must execute against PostgreSQL rather than relying exclusively on H2 or another in-memory database.

## 2.5 Start PostgreSQL

Start the existing PostgreSQL service:

bash

```bash
docker compose up -d postgres
```

Check the containers:

bash

```bash
docker compose ps
```

Inspect PostgreSQL logs:

bash

```bash
docker compose logs postgres
```

Verify that the database is ready before starting Spring Boot.

## 2.6 Start the application

Run:

bash

```bash
mvn spring-boot:run
```

Alternatively, build the executable JAR:

bash

```bash
mvn clean package
```

Then run:

bash

```bash
java -jar target/*.jar
```

Use the existing application configuration and environment variables.

Do not introduce a second database configuration just for Milestone 4.

## 2.7 Verify application startup

Inspect application logs.

Confirm:

- Spring Boot starts successfully.
- PostgreSQL connectivity succeeds.
- Flyway initializes successfully.
- Existing migrations are recognized.
- New migrations execute successfully.
- Hibernate validates the database schema.
- Spring Security initializes.
- No bean dependency errors occur.
- No unexpected database constraint errors occur.

## 2.8 Verify application health

If Spring Boot Actuator is enabled and the health endpoint is exposed:

bash

```bash
curl -i http://localhost:8080/actuator/health
```

Expected:

http

```http
HTTP/1.1 200 OK
```

Example response:

json

```json
{
  "status": "UP"
}
```

The response may contain additional health details depending on the existing Actuator configuration.

Do not expose sensitive health information publicly.

## 2.9 Verify Flyway migrations

Connect to PostgreSQL:

bash

```bash
docker compose exec postgres \
  psql -U finance_app -d finance_dev
```

Adjust the database credentials if the existing Docker Compose configuration uses different values.

Execute:

sql

```sql
SELECT
    installed_rank,
    version,
    description,
    success
FROM flyway_schema_history
ORDER BY installed_rank;
```

Confirm that all expected migrations succeeded.

Inspect the account table:

sql

```sql
\d financial_accounts
```

Inspect the category table:

sql

```sql
\d categories
```

Inspect the indexes:

sql

```sql
SELECT
    tablename,
    indexname,
    indexdef
FROM pg_indexes
WHERE tablename IN (
    'financial_accounts',
    'categories'
)
ORDER BY tablename, indexname;
```

The following indexes must exist:

text

```text
uq_financial_accounts_active_name
uq_categories_active_name_type
```

Verify that their definitions contain the appropriate partial-index predicates.

## 2.10 Verify account data

Execute:

sql

```sql
SELECT
    id,
    user_id,
    name,
    account_type,
    opening_balance,
    status,
    created_at,
    updated_at
FROM financial_accounts
ORDER BY created_at DESC;
```

Verify:

- Account ownership is populated.
- Opening balances are stored accurately.
- Account types use the expected enum values.
- Status values are valid.
- Archived records remain in the database.

## 2.11 Verify category data

Execute:

sql

```sql
SELECT
    id,
    user_id,
    name,
    category_type,
    status,
    created_at,
    updated_at
FROM categories
ORDER BY created_at DESC;
```

Verify:

- Category ownership is populated.
- Category types are valid.
- Active and inactive statuses are correct.
- Deactivated categories remain stored.

---

# 3\. API verification

## 3.1 Authentication setup

All API operations must use the existing Milestone 3 server-side session authentication.

Use a dedicated cookie jar for each test user.

For User A:

bash

```bash
touch user-a-cookies.txt
```

For User B:

bash

```bash
touch user-b-cookies.txt
```

Obtain a CSRF token:

bash

```bash
CSRF=$(curl -s \
  -c user-a-cookies.txt \
  -b user-a-cookies.txt \
  http://localhost:8080/api/v1/auth/csrf \
  | jq -r '.token')
```

Authenticate:

bash

```bash
curl -i \
  -c user-a-cookies.txt \
  -b user-a-cookies.txt \
  -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -H "X-CSRF-TOKEN: $CSRF" \
  -d '{
    "email": "test.user@example.com",
    "password": "A-strong-password-123"
  }'
```

Retrieve a fresh CSRF token after authentication:

bash

```bash
CSRF=$(curl -s \
  -c user-a-cookies.txt \
  -b user-a-cookies.txt \
  http://localhost:8080/api/v1/auth/csrf \
  | jq -r '.token')
```

Use this token for subsequent state-changing requests.

## 3.2 Account creation

Request:

bash

```bash
curl -i \
  -b user-a-cookies.txt \
  -X POST http://localhost:8080/api/v1/accounts \
  -H "Content-Type: application/json" \
  -H "X-CSRF-TOKEN: $CSRF" \
  -d '{
    "name": "Main Bank Account",
    "accountType": "BANK",
    "openingBalance": 1500.0000
  }'
```

Expected status:

text

```text
201 Created
```

Verify that the response contains:

- Account UUID.
- Account name.
- Account type.
- Opening balance.
- Active status.
- Creation timestamp.
- Update timestamp.

Save the returned account UUID:

bash

```bash
ACCOUNT_ID="<ACCOUNT_UUID>"
```

## 3.3 Account listing

bash

```bash
curl -i \
  -b user-a-cookies.txt \
  http://localhost:8080/api/v1/accounts
```

Expected:

text

```text
200 OK
```

Verify that only the authenticated user's accounts are returned.

## 3.4 Account retrieval

bash

```bash
curl -i \
  -b user-a-cookies.txt \
  http://localhost:8080/api/v1/accounts/$ACCOUNT_ID
```

Expected:

text

```text
200 OK
```

## 3.5 Account update

bash

```bash
curl -i \
  -b user-a-cookies.txt \
  -X PATCH \
  http://localhost:8080/api/v1/accounts/$ACCOUNT_ID \
  -H "Content-Type: application/json" \
  -H "X-CSRF-TOKEN: $CSRF" \
  -d '{
    "name": "Primary Bank Account"
  }'
```

Expected:

text

```text
200 OK
```

Verify that the account name changes while the opening balance and account type remain unchanged.

## 3.6 Account balance

bash

```bash
curl -i \
  -b user-a-cookies.txt \
  http://localhost:8080/api/v1/accounts/$ACCOUNT_ID/balance
```

Expected:

text

```text
200 OK
```

The response should contain:

json

```json
{
  "accountId": "<ACCOUNT_UUID>",
  "openingBalance": 1500.0000,
  "currentBalance": 1500.0000,
  "currencyCode": "OMR"
}
```

The example assumes the test user has OMR configured.

For Milestone 4:

text

```text
Current Balance = Opening Balance
```

## 3.7 Account-name uniqueness

Attempt to create another account with the same normalized name:

bash

```bash
curl -i \
  -b user-a-cookies.txt \
  -X POST http://localhost:8080/api/v1/accounts \
  -H "Content-Type: application/json" \
  -H "X-CSRF-TOKEN: $CSRF" \
  -d '{
    "name": "primary bank account",
    "accountType": "BANK",
    "openingBalance": 500
  }'
```

Expected:

text

```text
409 Conflict
```

Repeat using leading and trailing whitespace.

The application should normalize whitespace before persistence.

## 3.8 Account archiving

bash

```bash
curl -i \
  -b user-a-cookies.txt \
  -X POST \
  http://localhost:8080/api/v1/accounts/$ACCOUNT_ID/archive \
  -H "X-CSRF-TOKEN: $CSRF"
```

Expected:

text

```text
204 No Content
```

Verify that:

- The account remains in PostgreSQL.
- Its status is `ARCHIVED`.
- It cannot be updated.
- Its name is available for a new active account.

Create a replacement account using the same name.

Expected:

text

```text
201 Created
```

## 3.9 Category creation

Create an expense category:

bash

```bash
curl -i \
  -b user-a-cookies.txt \
  -X POST http://localhost:8080/api/v1/categories \
  -H "Content-Type: application/json" \
  -H "X-CSRF-TOKEN: $CSRF" \
  -d '{
    "name": "Groceries",
    "categoryType": "EXPENSE"
  }'
```

Expected:

text

```text
201 Created
```

Create an income category:

bash

```bash
curl -i \
  -b user-a-cookies.txt \
  -X POST http://localhost:8080/api/v1/categories \
  -H "Content-Type: application/json" \
  -H "X-CSRF-TOKEN: $CSRF" \
  -d '{
    "name": "Salary",
    "categoryType": "INCOME"
  }'
```

Expected:

text

```text
201 Created
```

## 3.10 Category listing

bash

```bash
curl -i \
  -b user-a-cookies.txt \
  http://localhost:8080/api/v1/categories
```

Expected:

text

```text
200 OK
```

Verify that only User A's categories are returned.

## 3.11 Category retrieval

bash

```bash
curl -i \
  -b user-a-cookies.txt \
  http://localhost:8080/api/v1/categories/<CATEGORY_ID>
```

Expected:

text

```text
200 OK
```

## 3.12 Category update

bash

```bash
curl -i \
  -b user-a-cookies.txt \
  -X PATCH \
  http://localhost:8080/api/v1/categories/<CATEGORY_ID> \
  -H "Content-Type: application/json" \
  -H "X-CSRF-TOKEN: $CSRF" \
  -d '{
    "name": "Food and Groceries"
  }'
```

Expected:

text

```text
200 OK
```

Category type must remain unchanged.

## 3.13 Category deactivation

bash

```bash
curl -i \
  -b user-a-cookies.txt \
  -X POST \
  http://localhost:8080/api/v1/categories/<CATEGORY_ID>/deactivate \
  -H "X-CSRF-TOKEN: $CSRF"
```

Expected:

text

```text
204 No Content
```

Verify that the category remains stored with status:

text

```text
INACTIVE
```

Attempt to rename the inactive category.

Expected:

text

```text
409 Conflict
```

Create another active category using its previous name and type.

Expected:

text

```text
201 Created
```

---

# 4\. Security regression tests

All security checks in this section are mandatory.

The purpose is to verify that Milestone 4 has not weakened Milestone 3 authentication, authorization, session management, or CSRF protection.

## 4.1 Unauthenticated account access

Without a session cookie:

bash

```bash
curl -i http://localhost:8080/api/v1/accounts
```

Expected:

text

```text
401 Unauthorized
```

Repeat for:

bash

```bash
curl -i http://localhost:8080/api/v1/accounts/<ACCOUNT_ID>
```

bash

```bash
curl -i http://localhost:8080/api/v1/accounts/<ACCOUNT_ID>/balance
```

## 4.2 Unauthenticated category access

Without a session cookie:

bash

```bash
curl -i http://localhost:8080/api/v1/categories
```

Expected:

text

```text
401 Unauthorized
```

Repeat for individual category retrieval.

## 4.3 Missing CSRF token

Use an authenticated session but omit the CSRF header.

Example:

bash

```bash
curl -i \
  -b user-a-cookies.txt \
  -X POST http://localhost:8080/api/v1/accounts \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Unauthorized Account",
    "accountType": "BANK",
    "openingBalance": 100
  }'
```

Expected:

text

```text
403 Forbidden
```

Repeat for:

- Account updates.
- Account archiving.
- Category creation.
- Category updates.
- Category deactivation.

## 4.4 Cross-user account isolation

Create an account as User A.

Record its UUID.

Authenticate User B using a separate cookie jar.

bash

```bash
curl -i \
  -b user-b-cookies.txt \
  http://localhost:8080/api/v1/accounts/<USER_A_ACCOUNT_ID>
```

Expected:

text

```text
404 Not Found
```

Repeat with:

text

```text
GET    /api/v1/accounts/{id}/balance
PATCH  /api/v1/accounts/{id}
POST   /api/v1/accounts/{id}/archive
```

Every operation must return 404 for an account owned by another user.

Verify that no account data was changed.

## 4.5 Cross-user category isolation

Create a category as User A.

Attempt retrieval as User B:

bash

```bash
curl -i \
  -b user-b-cookies.txt \
  http://localhost:8080/api/v1/categories/<USER_A_CATEGORY_ID>
```

Expected:

text

```text
404 Not Found
```

Repeat with:

text

```text
PATCH /api/v1/categories/{id}
POST  /api/v1/categories/{id}/deactivate
```

Verify that User B cannot read, modify, or deactivate User A's categories.

## 4.6 Client-supplied user ID rejection

Attempt to create an account with an additional `userId` field:

json

```json
{
  "userId": "another-user-uuid",
  "name": "Unauthorized Account",
  "accountType": "BANK",
  "openingBalance": 100
}
```

The authenticated session must determine ownership.

The application must never use the supplied `userId` to establish account ownership.

Depending on the configured Jackson behavior, unknown fields may be rejected or ignored. In either case, they must not affect ownership.

Repeat the same check for categories.

## 4.7 Account lifecycle restrictions

Archive an account.

Attempt:

text

```text
PATCH /api/v1/accounts/{id}
```

Expected:

text

```text
409 Conflict
```

Verify:

- Account status remains `ARCHIVED`.
- Account details are unchanged.
- The account cannot be reactivated through the Milestone 4 API.
- Physical deletion is not exposed.

## 4.8 Category lifecycle restrictions

Deactivate a category.

Attempt:

text

```text
PATCH /api/v1/categories/{id}
```

Expected:

text

```text
409 Conflict
```

Verify:

- Category status remains `INACTIVE`.
- Category name remains unchanged.
- Category type remains unchanged.
- The category cannot be reactivated through the Milestone 4 API.
- Physical deletion is not exposed.

## 4.9 Currency consistency

Use two test scenarios.

### Scenario A — User without accounts

1. Register a new user.
2. Authenticate.
3. Update the profile currency.
4. Verify that the update succeeds.
5. Confirm the new currency in PostgreSQL.

Expected: currency changes are allowed.

### Scenario B — User with an account

1. Authenticate a user.
2. Create a financial account.
3. Attempt to change the profile currency through `PATCH /api/v1/users/me`.

Example:

bash

```bash
curl -i \
  -b user-a-cookies.txt \
  -X PATCH http://localhost:8080/api/v1/users/me \
  -H "Content-Type: application/json" \
  -H "X-CSRF-TOKEN: $CSRF" \
  -d '{
    "currencyCode": "USD"
  }'
```

Expected:

text

```text
400 Bad Request
```

Verify that the original currency remains unchanged.

Repeat after archiving all accounts.

Expected: currency changes must still be rejected.

## 4.10 Currency concurrency verification

Verify the locking protocol using two concurrent operations:

- Account creation.
- Profile currency modification.

Both operations must acquire a pessimistic write lock on the same user row before performing their financial-state checks.

The test must establish that no execution order allows a user to change currency after an account has been created.

A simple sequential test does not establish this guarantee. Use a PostgreSQL-backed concurrency integration test.

## 4.11 Database uniqueness regression

Verify that the database independently enforces the uniqueness requirements.

For accounts:

- Same user, same active name: rejected.
- Same user, different capitalization: rejected.
- Same user, archived previous account: accepted.
- Different users, same active name: accepted.

For categories:

- Same user, same active name and type: rejected.
- Same user, different capitalization: rejected.
- Same user, different category types: accepted.
- Same user, inactive previous category: accepted.
- Different users, same active name and type: accepted.

The database must remain authoritative even if application-level validation is bypassed.

## 4.12 Monetary precision regression

Verify the following opening balance values:

| Input                       | Expected |
|-----------------------------|----------|
| `100`                       | Accepted |
| `100.1`                     | Accepted |
| `100.1234`                  | Accepted |
| `0`                         | Accepted |
| `-100.1234`                 | Accepted |
| `100.12345`                 | Rejected |
| More than 15 integer digits | Rejected |

Verify that values are persisted as PostgreSQL `NUMERIC(19,4)`.

No silent rounding is permitted at the API boundary.

## 4.13 Milestone 3 regression

Rerun the complete existing Milestone 3 automated test suite.

Confirm:

- Registration still works.
- Login still works.
- Logout still works.
- Password hashing remains functional.
- Session management remains functional.
- CSRF protection remains enabled.
- User profile retrieval works.
- User profile updates work.
- Cross-user profile isolation remains intact.
- Existing exception handling remains functional.

Do not consider Milestone 4 complete if an existing Milestone 3 test has regressed.

---

# 5\. Final verification commands

Execute the following commands before accepting Milestone 4.

bash

```bash
mvn clean compile
```

bash

```bash
mvn clean test
```

bash

```bash
docker compose ps
```

bash

```bash
docker compose logs postgres
```

bash

```bash
curl -i http://localhost:8080/actuator/health
```

Check the Flyway migration history and database indexes.

Review the application logs for:

- Failed migrations.
- SQL exceptions.
- Unexpected transaction rollbacks.
- Bean initialization failures.
- Constraint violations.
- Hibernate schema validation errors.

# 6\. Acceptance report

Complete this report after testing.

| Verification                 | Result  |
|------------------------------|---------|
| Maven compilation            | Pending |
| Existing Milestone 3 tests   | Pending |
| Account unit tests           | Pending |
| Category unit tests          | Pending |
| PostgreSQL integration tests | Pending |
| Account API verification     | Pending |
| Category API verification    | Pending |
| Authentication regression    | Pending |
| CSRF regression              | Pending |
| Ownership isolation          | Pending |
| Currency consistency         | Pending |
| Concurrent account creation  | Pending |
| Currency concurrency         | Pending |
| Application health           | Pending |

## Final acceptance criteria

Milestone 4 can be marked complete when:

1. The application compiles successfully.
2. All existing tests pass.
3. All new unit tests pass.
4. PostgreSQL integration tests pass.
5. All account API operations work.
6. All category API operations work.
7. Cross-user access is prevented.
8. Database uniqueness constraints are verified.
9. Currency consistency is verified, including concurrency.
10. Session authentication and CSRF protection remain functional.
11. Application health reports `UP`.

**Final build result:** `BUILD SUCCESS`

**Milestone status:** Pending verification

**Verified by:** \_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_

**Verification date:** \_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_

---

# 7\. Next milestone

**Milestone 5 — Income and Expense Transactions**

The next milestone will introduce:

- Income transaction management.
- Expense transaction management.
- Account and category validation.
- Transaction ownership enforcement.
- Financial balance calculations.
- Transaction voiding rules.
- Monthly income and expense summaries.

Milestone 5 must build on the account and category ownership rules established in Milestone 4.

Do not proceed until the Milestone 4 acceptance report has been completed.