# Recipe Service

REST service to manage recipes: create, get, update, delete and filter.

### Tech decisions

- Java 21, Spring Boot 4 (Web MVC).
- OpenAPI-first contract with code generation.
- DB: H2 in-memory for local runs and tests. Prod DB is not implemented yet, Postgres is planned.
- Flyway for schema changes. Migrations are in `src/main/resources/db/migration`.
- Invariants are validated in the API spec, not with DB CHECK constraints.
- Ingredient names are normalized in the service: trimmed and lowercased. The API accepts any case.
- Ingredient is embedded table, not a separate entity, doesn't have ID
- Lombok to reduce boilerplate.
- MapStruct for DTO/Domain/Entity mappings
- Update replaces whole recipe, including ingredients
- Idempotent delete
- Filter query using JPA Specifications, search is case-insensitive, filter values are normalized and deduped
- Batch fetch for one to many collection
- Test isolation with SQL truncate in integration tests

## TODO: production readiness checklist

- Concurrency control: optimistic locking on update, so parallel updates do not overwrite each other

## Build and test

### Pre-requisites

- JDK 21

### Build and test

```bash
./mvnw verify
```
