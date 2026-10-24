
# ADR 0007: User Identity and Profile Isolation

- Status: Accepted
- Date: 2026-10-20

## Context

The personal finance application is introducing user accounts and profile management. Subsequent milestones will add financial resources such as accounts, categories, and transactions. Those resources must remain isolated between users.

A client-supplied identifier must not be sufficient to access another user's data. The database must also enforce the uniqueness of account email addresses, including when concurrent registration requests occur.

## Decision

### User identity

- Represent each user with a UUID primary key.
- Store a normalized email address as the user's unique login identifier.
- Normalize email addresses consistently by trimming surrounding whitespace and converting to lowercase using `Locale.ROOT`.
- Enforce email uniqueness in PostgreSQL with a named unique constraint.
- Treat the UUID as an identifier, not as proof of authorization.
- Store the password hash separately from public profile data.

### Authentication and authorization boundary

- Resolve the authenticated user from the Spring Security principal.
- Implement current-user endpoints under `/api/v1/users/me`.
- Do not accept a user ID supplied by the client as the authority for selecting the current user's profile.
- Require authentication for private profile operations.
- Apply the same ownership rule to future accounts, categories, and transactions: access must be scoped to the authenticated user and verified on the server.

### Profile updates

- Permit updates only to explicitly supported profile fields.
- Do not expose ordinary profile-update operations for the user ID, password hash, or account status.
- Validate and normalize updated email addresses and currency codes.
- Enforce email uniqueness in the database and handle uniqueness conflicts in the application.
- Treat financial-data ownership and currency consistency as service-level business rules as those domain models are introduced.

### Database integrity

- Use Flyway versioned migrations to manage the user schema.
- Enforce normalized email format, currency-code format, and valid user status with database constraints where appropriate.
- Keep Hibernate schema management in validation mode rather than allowing automatic schema mutation.

## Consequences

### Positive

- UUID identifiers are stable and do not expose sequential database IDs.
- Database-enforced uniqueness protects against concurrent duplicate registrations.
- Principal-based identity reduces the risk of insecure direct object references in current-user APIs.
- Explicit ownership rules establish a foundation for future multi-user financial data isolation.

### Negative

- Email normalization rules must remain consistent across registration, login, and profile changes.
- Future repositories and services must consistently include ownership restrictions.
- Unique-constraint conflicts must be translated into safe, predictable API responses.

### Future considerations

- Add ownership columns and ownership-aware repository queries for financial resources.
- Add integration tests proving one user cannot read, modify, or delete another user's resources.
- Define the policy for changing a user's currency once financial accounts or transactions exist.
- Consider email verification and account recovery before production deployment.
- Review whether email changes require re-authentication or verification.

## Alternatives considered

### Sequential numeric user identifiers

Not selected for this design. UUIDs provide stable identifiers without exposing simple sequential database keys, although neither UUIDs nor opaque identifiers replace authorization checks.

### Client-supplied user IDs for current-user operations

Rejected because a client-controlled identifier can allow insecure direct object reference vulnerabilities if ownership checks are missing or inconsistent.

### Application-only email uniqueness

Rejected because a preliminary existence check cannot prevent concurrent registration requests from creating duplicates. PostgreSQL remains the final integrity boundary.
