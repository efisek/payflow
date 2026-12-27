# payflow

A mini payment and settlement platform, built step by step as a learning project for backend
development in payments. Merchants take payments, fees are deducted, refunds are possible, an
end-of-day job reconciles against a bank file, and merchant payouts are calculated.

> **Dummy project.** No real card data, no real PSP. Card numbers are test numbers only.

## Status

| Step | Topic | Status |
|---|---|---|
| S0 | Project setup, `GET /ping`, Spring Boot startup experiments | Done |
| S1 | Layers (controller → service → repository), `Money` value object, dependency injection | In progress |
| S2–S10 | State machine, PSP adapters, fees, reconciliation, concurrency, PostgreSQL, caching, transactions, resilience, security | Planned |

## Tech stack

Java 21 · Spring Boot 4.1 · Gradle (Kotlin DSL). Planned: PostgreSQL, Flyway, Testcontainers, Kafka,
Docker, Kubernetes, OpenTelemetry.

## Run locally

Requires JDK 21.

```bash
./gradlew build     # compile + test
./gradlew bootRun   # start on http://localhost:8080 (stop with Ctrl+C)
curl -i localhost:8080/ping
```

## How this repo is organized

- **One branch per step.** Each learning step is built on a short-lived branch
  (`feature/s1-layers`), opened as a pull request, reviewed and squash-merged into `main`.
  Every commit on `main` is one finished step.
- **Conventional Commits** (`feat(payment): ...`, `docs(s0): ...`, `fix: ...`).
- **`./gradlew build` must pass** before a step is merged.

```
src/main/java/com/payflow/payflow
├── controller   HTTP layer: request/response DTOs, validation, status codes
├── service      use cases (interfaces + impl)
├── repository   data access
├── domain       plain Java business logic, no Spring imports
├── dto          request/response records
├── exception    domain exceptions, error handling
└── config       configuration
```

## Docs

- [`docs/s0-notes.md`](docs/s0-notes.md): experiments per step (change, prediction, result, why)
- `docs/adr/`: architecture decision records (from the first real decision on)
