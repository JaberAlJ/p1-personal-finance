# Milestone 1 completion checklist

- [x] Maven project and Spring Boot entry point created
- [x] Docker Compose PostgreSQL service with named persistent volume
- [x] PostgreSQL health check configured
- [x] Environment-based database configuration
- [x] `.env` excluded from version control; `.env.example` uses a placeholder
- [x] Baseline Spring Boot context test added
- [x] README with local setup and teardown steps
- [x] Initial architecture decision records added
- [x] Run `mvn test` in a JDK 21 environment
- [x] Run `docker compose up -d postgres` and verify healthy status
- [x] Start the application and verify `/actuator/health` reports database health
