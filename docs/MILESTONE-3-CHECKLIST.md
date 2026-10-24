# Milestone 3 — User Registration and Authentication Checklist

## Objective

Implement secure user registration, login, logout, and current-user profile management while preserving existing Milestone 1–2 functionality.

## 1\. Dependencies and configuration

- [x] Add Spring Data JPA, Spring Security, and Spring Boot Validation dependencies.
- [x] Verify dependency compatibility with the existing Spring Boot version.
- [x] Configure Hibernate with `ddl-auto: validate`.
- [x] Preserve existing datasource, Flyway, Actuator, and logging settings.
- [x] Configure a 30-minute session inactivity timeout.
- [x] Configure HttpOnly and SameSite session cookies.
- [x] Enable Secure cookies in production HTTPS environments.

## 2\. Database and domain model

- [x] Inspect existing Flyway migrations and schema history.
- [x] Add a new versioned migration for the `users` table.
- [x] Never modify an already-applied migration.
- [x] Enforce normalized email uniqueness in PostgreSQL.
- [x] Add currency-code and user-status constraints.
- [x] Implement the `User` entity and `UserStatus` enum.
- [x] Implement `UserRepository`.

## 3\. Registration

- [x] Validate registration request fields.
- [x] Normalize email addresses consistently.
- [x] Validate supported ISO currency codes.
- [x] Hash passwords using BCrypt.
- [x] Enforce password length limits without silent truncation.
- [x] Return `201 Created` with a public user profile.
- [x] Return `409 Conflict` for duplicate email addresses.
- [x] Never expose password hashes in API responses.

## 4\. Authentication and sessions

- [x] Configure Spring Security and the authentication manager.
- [x] Return generic `401 Unauthorized` responses for invalid credentials.
- [x] Establish server-side sessions after successful login.
- [x] Rotate the session ID after authentication.
- [x] Persist the authenticated security context.
- [x] Reject disabled accounts.
- [x] Protect authenticated endpoints from unauthenticated access.

## 5\. CSRF protection

- [x] Keep CSRF protection enabled.
- [x] Implement `GET /api/v1/auth/csrf`.
- [x] Require valid CSRF tokens for registration and login.
- [x] Require valid CSRF tokens for profile updates and logout.
- [x] Fetch a fresh CSRF token after successful login.
- [x] Test missing and invalid CSRF tokens.

## 6\. Logout

- [x] Verify `POST /api/v1/auth/logout` is handled by Spring Security.
- [x] Require authentication and a valid CSRF token for logout.
- [x] Invalidate the server-side session.
- [x] Clear the security context and expire the session cookie.
- [x] Return `204 No Content` on successful logout.
- [x] Verify the former session cannot access protected endpoints.
- [x] Avoid registering a duplicate controller mapping for the logout URL.

## 7\. User profile

- [x] Implement `GET /api/v1/users/me`.
- [x] Implement `PATCH /api/v1/users/me`.
- [x] Derive user identity from the authenticated principal.
- [x] Never trust a client-supplied user ID to select the current user.
- [x] Validate email and currency changes.
- [x] Reject empty profile updates.
- [x] Handle concurrent email uniqueness conflicts.
- [x] Return only public profile fields.

## 8\. Error handling

- [x] Return consistent Problem Details responses.
- [x] Handle request validation errors.
- [x] Handle duplicate email and unsupported currency errors.
- [x] Return generic authentication errors.
- [x] Avoid exposing stack traces, SQL details, or internal secrets.

## 9\. Tests and verification

- [x] Run `mvn -DskipTests compile`.
- [x] Run `mvn clean test`.
- [x] Test registration and password hashing.
- [x] Test duplicate email registration.
- [x] Test unsupported currency and password limits.
- [x] Test successful and failed login.
- [x] Test session ID rotation.
- [x] Test CSRF enforcement.
- [x] Test successful logout and session invalidation.
- [x] Test protected endpoints with and without authentication.
- [x] Test profile updates and user isolation.
- [x] Verify Flyway migrations apply successfully.
- [x] Verify `/actuator/health` returns HTTP 200.

## 10\. Documentation and security review

- [x] Document authentication and CSRF workflows in the README.
- [x] Update `.env.example` without adding real credentials.
- [x] Add the Milestone 3 architecture decision records.
- [x] Configure HTTPS and Secure cookies in production.
- [x] Plan login and registration rate limiting.
- [x] Review security logging and secret management.
- [x] Confirm existing Milestone 1–2 functionality remains intact.

## Completion criteria

Milestone 3 is complete when the implementation builds, automated tests pass, migrations validate successfully, authentication and logout behave correctly, CSRF protection is verified, user isolation is demonstrated, and the documentation is updated.
