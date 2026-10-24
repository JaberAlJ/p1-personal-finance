
# ADR 0006: Password Hashing and CSRF Protection

- Status: Accepted
- Date: 2026-10-20

## Context

Milestone 3 introduces password-based registration and authentication using browser-compatible HTTP sessions. The application must protect credentials at rest and prevent cross-site request forgery against state-changing endpoints.

Because authentication uses cookies, browsers may attach session cookies automatically to requests. Authentication alone therefore does not establish that a state-changing request was intentionally initiated by the application user.

## Decision

### Password storage

- Store only password hashes, never plaintext passwords.
- Use Spring Security's BCrypt password encoder with a configurable, benchmarked work factor. The initial implementation uses BCrypt with a work factor of 12.
- Enforce password validation on the server, including minimum length and a documented maximum compatible with the selected encoder.
- Enforce the encoder's effective input-length limit in UTF-8 bytes so that distinct passwords are not silently treated as equivalent through truncation.
- Never include passwords or password hashes in API responses or application logs.
- Reassess the work factor as hardware and security requirements change.

### CSRF protection

- Keep Spring Security CSRF protection enabled for session-authenticated requests.
- Use a server-side HTTP-session-backed CSRF token repository.
- Provide a token retrieval endpoint at `GET /api/v1/auth/csrf`.
- Require a valid CSRF token for state-changing operations, including registration, login, profile updates, and logout.
- Accept the token through the `X-CSRF-TOKEN` header or the configured request parameter.
- Rotate the session ID following successful authentication and invalidate the pre-authentication CSRF token.
- Require clients to retrieve a fresh CSRF token after login.

### Session and cookie protection

- Use HttpOnly session cookies.
- Use SameSite=Lax as a baseline defense against cross-site cookie transmission.
- Set Secure cookies in production over HTTPS.
- Invalidate the server-side session during logout and expire the session cookie.

## Consequences

### Positive

- BCrypt slows offline password guessing if password hashes are exposed.
- Server-side CSRF tokens provide an additional defense for cookie-authenticated state-changing requests.
- Session rotation helps mitigate session fixation.
- Cookie restrictions reduce exposure to common browser-based attacks.

### Negative

- Password hashing adds computational cost to registration and login.
- CSRF tokens add steps to client request workflows.
- Session and CSRF behavior require integration tests, including login, logout, and token renewal.

### Security considerations

- HTTPS is mandatory for production authentication traffic.
- Authentication endpoints require rate limiting and monitoring before public production exposure.
- Never log credentials, session identifiers, or CSRF tokens.
- Configure appropriate request-size limits and validation error handling.
- Review password policy and encoder settings as the application evolves.

## Alternatives considered

### Plaintext or reversible password storage

Rejected because a database compromise would expose credentials directly or make recovery of the original passwords possible.

### Stateless authentication without CSRF tokens

Not selected because the chosen authentication mechanism relies on browser-managed session cookies, which can be attached automatically to cross-site requests.

### Cookie-based CSRF tokens readable by JavaScript

Not selected for this implementation. A server-side session-backed token is used instead, with the token returned by the CSRF endpoint and supplied in a request header.
