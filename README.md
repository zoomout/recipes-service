# Recipe Service

REST service to manage recipes: create, get, update, delete and filter.

### Tech decisions

- Java 21, Spring Boot 4 (Web MVC).
- OpenAPI-first contract with code generation.
- DB: H2 in-memory for local runs and tests. Prod DB is not implemented yet, Postgres is planned.
- Flyway for schema changes. Migrations are in `src/main/resources/db/migration`.
- Invariants are validated in the API spec, not with DB CHECK constraints.
- Lombok to reduce boilerplate.

## Build and test

### Pre-requisites

- JDK 21

### Build and test

```bash
./mvnw verify
```
