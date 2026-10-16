# ADR 0002: Use Java 21, Spring Boot 3.5, and Maven

- **Status:** Accepted
- **Date:** 2026-10-16

## Context

The project needs a supported Java baseline, a conventional build, and an ecosystem with mature testing and persistence integrations.

## Decision

Use Java 21, Maven, and Spring Boot 3.5.16 as the initial baseline. Keep dependency versions managed by the Spring Boot parent unless a documented compatibility need requires an override.

## Consequences

- Developers need JDK 21 and Maven 3.9 or later.
- Dependency upgrades should be tested as a cohesive set.
- Reassess the framework baseline during planned maintenance rather than changing versions ad hoc.
