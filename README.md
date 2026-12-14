# Recipe Service

REST service to manage recipes: create, get, update, delete and filter.

### Requirements clarifications

Questions to ask a product owner (with assumptions made).

- Are recipes private for a user or shared? Assumption: shared; everyone reads all, only creator or Admin Updates/Deletes.
- "For 4 people" exactly 4 servings or at least 4? Assumption: exact match.
- Ingredient matching by exact name, substring or synonyms? Assumption: exact match on the normalized name (trimmed, lowercased)
- Several included ingredients means ALL or ANY? Assumption: ALL.
- Instructions search: substring, fuzzy? Assumption: case-insensitive substring; real full text search can be done in Prod using Postgres/Elasticsearch.
- Is ingredient duplication allowed? Assumption: no, reject with 400
- Locale/Language? Assumption: ASCII symbols only
- Is concurrency control in scope? Assumption: yes, for now simple last write wins. Locks are out of scope for now.
- What are performance requirements (RPS, volume)? Assumptions: out of scope for test assignment.

### Tech decisions

- Java 21, Spring Boot 4 (Web MVC, Security, JPA/Hibernate, Actuator).
- OpenAPI-first contract with code generation.
- DB: H2 in-memory for tests. Postgres for prod (not implemented), it supports full text search and fuzzy search.
- Flyway for schema evolution and data migration.
- Ingredient is embedded table, not a separate entity, doesn't have ID and lifecycle on its own.
- Lombok and MapStruct to reduce boilerplate.
- Authentication: this service validates bearer JWTs (signature, issuer, audience via JWKS) issued by 
  an external identity provider; it does not authenticate users itself. 
  The validated token's `sub` claim is trusted as the user ID.
- Authorization: roles claim mapped to Spring authorities. Spring Security's OAuth2 resource server module is used to 
  validate the JWT (no OAuth2 grant flow is implemented by this service).
- Filter query using JPA Specifications, search is case-insensitive, filter values are normalized and deduped
- Pagination for the Get recipes filter API
- Actuator runs on a separate management port, bound to localhost by default. The public port requires
  authentication for all paths except the OpenAPI spec.

## TODO: production readiness checklist

- Add WAF security / DDOS filter
- Add API Gateway (routing, token validation, rate limits)
- Protect gateway to service connection: private networking (VNet, Private Endpoint, NSG allow-list) 
  plus caller authentication (mTLS client certificate, or an Entra ID token obtained via GW managed identity)
- Add OAuth2 scopes for fine-grained permissions
- Real database: e.g. PostgreSQL 
- Full text search in Postgres (`tsvector` + GIN), or if bigger scale - Elasticsearch
- Improve logging: add trace id, JSON format
- Monitoring and alerting: metrics, dashboards, alerts
- Add API versioning
- Distributed tracing (e.g. OpenTelemetry)
- Resiliency: rate limiter, retry, circuit breaker etc
- CI/CD pipeline (build, test, Sonarqube, dependency security scanning, lint scan, deploy, etc)
- Performance testing/Concurrency control: check query performance and indexes with realistic data volumes
- Secrets management: DB credentials and keys from a secret store (e.g. KeyVault)
- Automated dependency updates (e.g. Renovate)
- Improve test coverage and measure via JaCoCo with a minimum threshold
- Separate dev module for manual testing configs and beans

## Build and test

### Pre-requisites

- JDK 21

### Build and test

```bash
./mvnw clean verify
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
