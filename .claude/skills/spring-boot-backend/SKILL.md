---
name: spring-boot-backend
description: Conventions for Spring Boot 3.x + Spring Web + Spring Data JPA (MySQL) + Jakarta Validation + MapStruct + springdoc-openapi + Spring Security/JWT + JUnit5/Mockito services. Use when writing/modifying Spring Boot backend code in the microservice system.
---

# Spring Boot Backend Skill

Stack: **Spring Boot 3.x + Spring Web (MVC) + Spring Data JPA (Hibernate) + MySQL + Jakarta Bean Validation + MapStruct + springdoc-openapi + Spring Security (JWT) + JUnit 5 + Mockito**.

Apply together with the `clean-code-architecture` skill (SOLID, Domain/Application/Infrastructure layering) and the `microservice-architecture` skill (boundaries between services, when to call REST vs publish a Kafka event). This skill covers the concrete conventions inside one service.

Build: **Gradle (Kotlin DSL) + wrapper**, versions declared in `backend/gradle/libs.versions.toml`; do not hardcode versions in a module's `build.gradle.kts`. Test: `cd backend && ./gradlew test` (Java 21).

## Package structure (by layer, within one service)

```
com.company.orderservice/
├── controller/          # REST endpoint — only receives the request, calls the service, returns the response. NO business logic.
├── service/              # business logic, orchestrates use cases
│   └── impl/
├── repository/           # Spring Data JPA repository interfaces
├── entity/               # JPA Entity — NEVER returned directly from the API
├── dto/
│   ├── request/          # DTOs received from the client
│   └── response/         # DTOs returned to the client
├── mapper/               # MapStruct mapper: Entity <-> DTO
├── exception/            # custom exceptions + @ControllerAdvice
├── config/               # SecurityConfig, OpenApiConfig, KafkaConfig...
├── client/               # REST calls to other services (Feign/RestClient)
└── messaging/             # Kafka producer/consumer for this service
```

## Layer rules (mandatory)

- **Controller**: must not call a Repository directly and must not contain business-rule `if/else`. It only receives the DTO, validates (`@Valid`), calls the Service, and maps the result.
- **Entities are never returned from the API** — always map to a Response DTO via MapStruct. Reasons: avoid leaking sensitive fields, avoid lazy-loading exceptions during JSON serialization, and decouple the API contract from the DB schema (changing the DB does not change the API).
- **The Service layer holds the real business logic** — if a service class has too many unrelated methods, split it by use case (e.g. `OrderCreationService`, `OrderCancellationService` instead of one giant `OrderService`).

## DTO & MapStruct

- Separate request/response DTOs for each use case that needs different fields — do not share one "big" DTO across endpoints with different purposes (extra fields cause confusion about optional/required).
- Place MapStruct interfaces next to the related DTO/Entity and use `@Mapper(componentModel = "spring")` so Spring injects them.
- Complex mapping (computation, calling another service) → do not cram it into long, hard-to-read MapStruct `@Mapping` expressions; handle it in the Service and map only simple fields.

## Spring Data JPA + MySQL — avoiding common performance pitfalls

- **Avoid N+1 queries**: use `@EntityGraph` or `JOIN FETCH` in `@Query` when related associations are known to be needed, instead of letting Hibernate lazy-load each one inside a loop.
- `@OneToMany`/`@ManyToMany` associations **must be `FetchType.LAZY`** by default (do not rely on JPA's default EAGER for `@ManyToOne`/`@OneToOne` unless always needed — set lazy explicitly).
- Do not `SELECT *` through the Entity when a list only displays a few fields — use DTO projections (`interface-based projection` or a constructor expression in JPQL) for list/search APIs.
- Indexes: add `@Table(indexes = ...)` or a migration script for columns frequently used for filtering/sorting (`WHERE`, `ORDER BY`).
- Transactions: put `@Transactional` on the Service layer (not on Controller/Repository) and keep the transaction scope as short as possible — do not call external APIs/Kafka inside an open DB transaction (avoids holding connections for long and unpredictable rollbacks if the external call fails).

## Validation

- Validate input on DTOs with Jakarta annotations (`@NotNull`, `@Size`, `@Email`...) — fail fast at the Controller via `@Valid`; do not let invalid input reach the Service before being detected.
- Business-rule validation (e.g. "an order can only be cancelled while it is PENDING") goes in the Service and throws an explicit custom exception (not a generic `RuntimeException`).
- Have one `@ControllerAdvice` (`GlobalExceptionHandler`) for centralized handling, returning errors in a consistent system-wide format (status code, error code, message) — apply the same format to every service in the system so the FE handles errors uniformly.

## springdoc-openapi

- Every public endpoint must have `@Operation(summary = ...)` and explicitly declare its response DTO — so the FE can generate types/clients automatically from OpenAPI and avoid contract drift.
- Define clearly which DTO fields are `required`; use the `@Schema` annotation when the field name alone is not clear enough.

## Spring Security + JWT

- Stateless — no sessions; every request is authenticated via a JWT in the `Authorization` header.
- Secrets/signing keys are not hardcoded in code — provide them via environment variables (fits the chosen Docker production setup).
- Authorize by role/permission at method level (`@PreAuthorize`) for complex business rules, not only through generic URL patterns.

## Testing

- Every task must include both unit tests and integration tests.
- **Unit tests (JUnit5 + Mockito)**: mainly test the Service layer — mock Repository/Client and focus on business logic/conditional branches.
- **Integration tests (MockMvc + Testcontainers)**: use **Testcontainers** with a real MySQL (not H2) to test real Repositories/queries, avoiding "passes tests but fails on real MySQL" bugs caused by dialect differences.
- Controller tests: use `@WebMvcTest` or MockMvc, mocking the Service layer — test request/response mapping, validation and the exception handler; do not re-test business logic (already tested in the Service).

## Spring Boot specific performance

- Connection pool (HikariCP, Spring Boot's default) — tune `maximum-pool-size` to actual load; do not leave the default if the service has high traffic.
- Cache (`@Cacheable`, Redis if needed) for read-heavy, rarely changing data — always with a clear invalidation strategy when the source data changes.
- Any loop calling an API/Kafka/DB within one request (N calls for N items) → prefer batching (batch API, `IN` query, batched Kafka messages) instead of N sequential calls.
