# Recipe Service

REST service to manage recipes: create, get, update, delete and filter.

### Tech decisions

- Java 21, Spring Boot 4 (Web MVC, Security, JPA/Hibernate).
- OpenAPI-first contract with code generation.
- DB: H2 in-memory for local runs and tests. Prod DB is not implemented yet, Postgres is planned.
- Flyway for schema changes. Migrations are in `src/main/resources/db/migration`.
- Invariants are validated in the API spec, not with DB CHECK constraints.
- Ingredient names are normalized in the service: trimmed and lowercased. The API accepts any case.
- Ingredient is embedded table, not a separate entity, doesn't have ID
- Lombok to reduce boilerplate.
- MapStruct for DTO/Domain/Entity mappings
- Authentication: OAuth2 resource server, JWT. User ID in `sub` claim, roles in `roles` claim.
- Authorization: every authenticated user can read and filter all recipes. Admin and creator can update/delete.
- Update replaces whole recipe, including ingredients
- Idempotent delete
- Filter query using JPA Specifications, search is case-insensitive, filter values are normalized and deduped
- Batch fetch for one to many collection
- Pagination for the get recipes filter API
- Test isolation with SQL truncate in integration tests
- A `local-dev` profile for manual testing: seeded in-memory DB and security turned off, so no identity provider
  and no token are needed. The profile acts as a single admin user and is meant for local runs only

## TODO: production readiness checklist

- Concurrency control: optimistic locking on update, so parallel updates do not overwrite each other
- Make sure the `local-dev` profile, which turns security off, can never be enabled outside local runs
- Code style and static analysis in the build: Spotless and Checkstyle with a shared formatter, plus a pre-commit hook
- Test coverage report (JaCoCo) with a minimum threshold, so coverage cannot drop unnoticed
- Time ordered IDs (UUID v7) instead of random UUIDs, for better index locality on large tables

## Build and test

### Pre-requisites

- JDK 21

### Build and test

```bash
./mvnw verify
```

### Run and test manually

The `local-dev` profile starts the app with a seeded in-memory database and security turned off, so no identity
provider and no token are needed.

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=local-dev
```

Test manually:

```bash
# create a recipe
curl -X POST localhost:8080/api/v1/recipes \
  -H 'Content-Type: application/json' \
  -d '{"name":"Recipe F","instructions":"Step one: mix the ingredients. Step two: bake in the oven.","servings":4,"ingredients":[{"name":"ingredient-a","vegetarian":true,"quantity":100,"unit":"g"},{"name":"ingredient-b","vegetarian":true,"quantity":200,"unit":"g"}]}'
```

```bash
# all vegetarian recipes for 4 people without ingredient-a
curl 'localhost:8080/api/v1/recipes?vegetarian=true&servings=4&excludeIngredients=ingredient-a'

# recipes for 4 people with ingredient-a as an ingredient
curl 'localhost:8080/api/v1/recipes?servings=4&includeIngredients=ingredient-a'

# recipes without ingredient-c that have "oven" in the instructions
curl 'localhost:8080/api/v1/recipes?excludeIngredients=ingredient-c&instructionsContain=oven'
```
