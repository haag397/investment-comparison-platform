# Investment Hindsight — Architecture

## 1. Current Scope

The MVP begins as one Spring Boot application and one PostgreSQL database. It
is a simple modular monolith, not a distributed system.

The current foundation includes:

- a versioned REST API
- OpenAPI and Swagger UI
- PostgreSQL connectivity
- Flyway migration support
- Docker Compose for local PostgreSQL
- a technical health endpoint

It does not include market-data providers, investment calculations, comparison
behavior, a frontend, or authentication.

---

## 2. Logical Layers

The base package is `com.investmenthindsight`.

| Package | Responsibility |
| --- | --- |
| `api` | HTTP controllers, request/response DTOs, validation, and API error mapping |
| `application` | Use-case orchestration and transaction boundaries |
| `domain` | Provider-independent business models and calculation rules |
| `infrastructure` | Framework configuration, persistence, and external provider adapters |

Dependencies must point inward: API and infrastructure may call application
ports; application may use domain behavior; domain must not depend on HTTP,
database, Spring, or provider-specific types.

---

## 3. Current Runtime

```text
HTTP client
    |
Spring Boot REST API
    |
PostgreSQL
```

Flyway owns schema evolution. No domain table or placeholder future table is
created by the foundation. Comparison requests and results are not persisted.

---

## 4. Deferred Components

The following belong to later MVP stages:

- provider-independent market-data ports
- verified provider adapters
- normalized historical-data persistence
- the investment calculation domain
- the comparison application use case
- `POST /api/v1/comparisons`

These components must follow `BUSINESS.md`, `CALCULATION-RULES.md`,
`DATA-SOURCES.md`, and `API-CONTRACT.md` when introduced.
