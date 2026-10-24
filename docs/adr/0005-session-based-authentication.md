
# ADR 0005: Session-Based Authentication

- Status: Accepted
- Date: 2026-10-20

## Context

Milestone 3 introduces user registration, login, logout, and authenticated profile access. The application needs a consistent authentication mechanism that integrates with Spring Security, protects private user data, and remains suitable for a browser-based client.

The existing architecture uses a Java/Spring Boot modular monolith, Maven, PostgreSQL, and Flyway-managed database migrations. Authentication must fit this architecture without introducing an unnecessary identity service or separate authentication infrastructure.

## Decision

Use Spring Security with server-side HTTP sessions for authenticated requests.

- Authenticate users using their normalized email address and password.
- Persist the authenticated security context in the HTTP session.
- Use the session cookie to associate subsequent requests with the authenticated session.
- Rotate the session ID after successful authentication to mitigate session fixation.
- Invalidate the session on logout and clear the associated authentication state.
- Protect authenticated API endpoints by default, explicitly permitting only required public endpoints and health checks.
- Derive the current user's identity from the authenticated principal rather than a client-supplied user ID.
- Configure a session inactivity timeout and secure cookie attributes.

The session cookie must be HttpOnly and use SameSite=Lax. The Secure attribute must be enabled in production over HTTPS. Local HTTP development may disable Secure through environment-specific configuration.

## Consequences

### Positive

- Integrates with Spring Security's authentication, authorization, and session-management facilities.
- Keeps authentication state on the server rather than exposing signed bearer tokens to browser JavaScript.
- Supports centralized session invalidation during logout.
- Provides a straightforward basis for isolating user-owned financial data.

### Negative

- Requires server-side session storage and appropriate session lifecycle management.
- Session persistence and sharing must be addressed if the application later runs across multiple instances.
- Browser clients must preserve cookies and follow the CSRF protection workflow.

### Operational considerations

- Use HTTPS in production.
- Configure session timeout and cookie attributes for each deployment environment.
- Consider a shared session store if horizontal scaling requires it.
- Apply rate limiting and monitoring to authentication endpoints before public production exposure.

## Alternatives considered

### Stateless JWT authentication

Not selected for this milestone. JWT authentication introduces token lifecycle, expiration, revocation, and browser-storage considerations that are not necessary for the current session-based application.

### External identity provider

Not selected for this milestone. An external identity provider may become appropriate if the application later requires federated login, enterprise identity integration, or delegated authentication.
