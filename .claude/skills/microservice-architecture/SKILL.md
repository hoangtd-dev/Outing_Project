---
name: microservice-architecture
description: Microservice design principles for this system — database-per-schema in a single MySQL instance, REST sync calls between services, Kafka for async events, Docker for production. Use when designing service boundaries, deciding between a REST call and an event, or writing Docker/docker-compose.
---

# Microservice Architecture Skill

Apply together with `clean-code-architecture` and `spring-boot-backend`. This skill governs **the boundaries between services** — the part most often violated in real-world microservices, so agents (especially `pm-reviewer` and `code-reviewer`) must check the rules below carefully.

## Decisions settled for this system

1. **One MySQL instance, each service has its own schema/database** within that instance (not one schema shared by all services).
2. **Sync calls between services**: use **REST** (OpenFeign or RestClient/WebClient on the Spring Boot side).
3. **Async/events**: use **Kafka** for all event-style communication (no parallel RabbitMQ, to avoid maintaining 2 messaging systems).
4. **Docker targeting production** — Dockerfiles and compose must be production-ready from the start (see the Docker section below), not written to "only run on a dev machine".

## Database-per-schema rules (MANDATORY, must not be violated)

- Each service has its own schema/database within the same MySQL instance. Example: `order_service_db`, `inventory_service_db`, `user_service_db` — all on one MySQL server, but **fully isolated in terms of access rights**.
- **Service A must NEVER JOIN or directly query tables in a schema owned by service B** — even though MySQL technically allows it (same instance, so joins work). This is the most serious architectural violation to block during review.
- Each service uses its own MySQL user, with privileges (GRANT) only on its own schema — blocking cross-access at the DB level, not just relying on "discipline" at the code level.
- To get data from another service → only 2 valid ways: **call that service's REST API**, or **consume Kafka events** it publishes and store the needed copy ("local cache"/read model) in your own schema.
- Each service's migrations (Flyway) manage only its own schema — no shared migration file touching multiple schemas.

## When to use a REST sync call vs a Kafka event

| Situation | Use |
|---|---|
| Data is needed immediately to respond to the client (e.g. creating an Order must check whether Inventory has stock) | **REST sync call** |
| An action happens and several other services need to know to react, but do NOT need to wait for the result (e.g. OrderCreated → Inventory deducts stock, Notification sends email, Analytics logs) | **Kafka event** |
| Service A needs to keep a reduced copy of Service B's data to avoid constant REST calls (e.g. Order service needs product names for display without calling Product service every time) | **Kafka event** to sync a "local read model"; do NOT query Product service's DB directly |
| A multi-step chain of actions, each step in a different service, needing all to succeed or roll back | Consider the **Saga pattern** via Kafka (choreography) — do not use distributed transactions (2PC) across services; not feasible/advisable in microservices |

### Warning against a "distributed monolith"
- If one client request must make sequential REST calls through > 2-3 services before responding (A calls B, B calls C, C calls D...) → this signals wrong service boundaries; revisit the service split or move some of it to event-driven.
- Do not publish a Kafka event and also call REST "to be safe" for the same purpose — pick one approach clearly per the table above.

## Kafka — conventions

- Name topics as `<domain>.<event-name>` (e.g. `order.created`, `inventory.stock-reserved`), with a version in the name if the event schema may change in a backward-incompatible way (`order.created.v2`).
- Event payloads are dedicated DTOs (not Entities), with `eventId` and `occurredAt` fields so consumers can debug/dedupe easily.
- Consumers must be **idempotent** — handle receiving duplicate events (Kafka guarantees at-least-once, not exactly-once by default).
- Producers: publish the event only after the service's own DB transaction has committed successfully (avoid publishing an event and then the transaction rolling back → "ghost" event). Consider the Outbox pattern if a strict guarantee between DB write and event publish is needed.

## Docker — production-oriented (per the settled decision)

- **Multi-stage builds** for both Spring Boot (build with Gradle in stage 1, copy the jar onto a small JRE base image in stage 2) and React (build static files in stage 1, serve via Nginx in stage 2) — reduces image size and keeps the build toolchain out of the runtime image.
- Every service has a healthcheck (`HEALTHCHECK` in the Dockerfile or `healthcheck` in compose) — use Spring Boot Actuator `/actuator/health` as the check endpoint.
- Do not run containers as `root` — create a dedicated user in the Dockerfile.
- Environment variables (DB credentials, JWT secret, Kafka broker address) are passed via env vars/secrets, never hardcoded in the image or committed to the repo.
- `docker-compose.yml` is for local/dev to spin up the whole system (services + MySQL + Kafka + Zookeeper/KRaft) — but each service's Dockerfile is written to the standard needed for real deployment (K8s/ECS later) without rewriting.
- Resource limits (CPU/memory) should be declared in compose right away (`deploy.resources` or `mem_limit`) to build the habit early, even if not enforced locally.

## Quick review checklist for `code-reviewer` when reviewing code involving other services

1. Does the code query another service's schema directly? → **block immediately, critical**.
2. Is it making too many sequential REST calls across services in one request? → warn, suggest revisiting boundaries or moving to events.
3. Do Kafka consumers handle idempotency (check whether the event was already processed before applying it)?
4. Are secrets/credentials hardcoded in Dockerfiles/code?
5. Are this service's Entities returned directly via REST to other services (must go through DTOs, same rule as the client API)?
