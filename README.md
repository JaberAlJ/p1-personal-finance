****# P1 — Personal Finance & Budget Engine

A Java/Spring Boot modular monolith for personal finance tracking and category-based monthly budgeting.

## Milestone 1 scope

This repository currently contains the application foundation only:
- Maven build and Spring Boot application entry point
- PostgreSQL development service through Docker Compose
- Externalized datasource configuration
- Actuator health endpoint
- Minimal application context test
- Architecture decision records

No financial domain entities, database migrations, authentication endpoints, or transaction APIs are included in this milestone.

## Prerequisites

- JDK 21
- Maven 3.9+
- Docker Engine with Docker Compose v2

Confirm local tools:

```bash
java -version
mvn -version
docker compose version
```

## Local setup

1. Copy `.env.example` to `.env`.
2. Replace the example password with a local development password. Keep `.env` untracked.
3. Start PostgreSQL:

   ```bash
   docker compose up -d postgres
   docker compose ps
   ```

   Wait until the `postgres` service reports `healthy`.

4. Run tests:

   ```bash
   mvn test
   ```

5. Start the application from the project root:

   ```bash
   set -a
   . ./.env
   set +a
   mvn spring-boot:run
   ```

   On PowerShell, set the datasource variables in the shell environment before running Maven, or use your IDE's run configuration.

6. Check the health endpoint:

   ```bash
   curl http://localhost:8080/actuator/health
   ```

   The response should report application health and the PostgreSQL datasource health.

## Stop services

```bash
docker compose down
```

The named `p1-postgres-data` volume preserves local database data. To delete that development data permanently:

```bash
docker compose down -v
```

Use the volume deletion command only when you intend to remove the local database contents.

## Configuration

Spring Boot reads `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD`, and `SERVER_PORT` from the environment. Defaults in `src/main/resources/application.yml` support the documented local setup.

Do not commit `.env`, production credentials, tokens, or other secrets. `.env.example` contains placeholders only.

## Project structure

```text
p1-personal-finance/
├── pom.xml
├── compose.yaml
├── .env.example
├── .gitignore
├── README.md
├── docs/adr/
├── src/main/java/com/example/finance/
├── src/main/resources/
└── src/test/java/com/example/finance/
```

## Architecture baseline

- Modular monolith with clear domain/application/infrastructure boundaries as business functionality is introduced
- Java 21 and Maven
- Spring Boot 3.5.16
- PostgreSQL for persistent storage
- Flyway migrations will be introduced with the first schema milestone; Hibernate will not manage production schema changes
- User ownership and financial integrity enforced in application logic and, where practical, database constraints

See `docs/adr/` for the initial decisions.

## Database migrations

Flyway runs versioned SQL migrations at application startup from `src/main/resources/db/migration`.
Do not edit a migration after it has been applied in a shared environment; create a new versioned migration instead.
Hibernate schema mutation is not used to manage the schema.

Milestone 2 adds only a technical baseline table to prove the migration path works. Financial domain tables will be introduced in later milestones.

## Authentication

The API uses Spring Security with server-side HTTP sessions.

- Fetch a CSRF token from `GET /api/v1/auth/csrf` before registration or login.
- Send the returned token in the `X-CSRF-TOKEN` header for state-changing requests.
- A successful login establishes a server-side session using the `JSESSIONID` cookie.
- Fetch a fresh CSRF token after login.
- Log out using `POST /api/v1/auth/logout` with a valid CSRF token.
- The session cookie is HttpOnly and uses SameSite=Lax.
- Enable `SESSION_COOKIE_SECURE=true` when the application is served over HTTPS.

Registration and login are public endpoints, but CSRF protection still applies.
The current user's profile is available through `GET /api/v1/users/me`.
