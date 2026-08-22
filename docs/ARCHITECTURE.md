# Investment Hindsight — MVP Architecture

## 1. Runtime Scope

The MVP is one Spring Boot application and one PostgreSQL database. It is a
modular monolith, not a microservice system. Its only product use case is
`POST /api/v1/comparisons`; the health and OpenAPI endpoints are operational
support.

```text
HTTP request
    -> api (validation and representation)
    -> application (all-or-nothing orchestration)
    -> domain (BigDecimal calculation and ranking)
    -> application ports
       -> cache-first PostgreSQL repository
       -> CoinGecko / Twelve Data / Navasan adapters on cache miss
```

No frontend, authentication, user model, comparison history, queue, scheduler,
secondary provider fallback, or future asset abstraction is included.

## 2. Layer Boundaries

The base package is `com.investmenthindsight`.

| Layer | Responsibility |
| --- | --- |
| `api` | Versioned controllers, JSON DTOs, output rounding, error mapping, trace IDs |
| `application` | Input validation, comparison orchestration, provider/repository ports |
| `domain` | Assets, normalized observations, formulas, exact ranking |
| `infrastructure` | Spring configuration, JDBC/Flyway, HTTP client, real provider payload parsing |

The domain has no dependency on HTTP, SQL, or provider JSON. Infrastructure
implements application ports. Controllers do not calculate values or call a
provider directly.

## 3. Market-Data Flow

For each required series and requested date, `CachedMarketDataGateway` selects
the sole configured adapter, searches PostgreSQL by series/provider/requested
date, and returns the normalized row if found. On a miss, the adapter requests
the bounded fallback window, chooses only the nearest observation at or before
the requested date, normalizes it, and persists it before calculation.

The migration creates only `market_data_observation`. It holds the numeric
value without a database scale restriction plus quote unit, requested/effective
dates, provider, price type, timezone, and retrieval timestamp. A unique key on
series/provider/requested date prevents duplicate cache entries. Comparison
requests and results are intentionally transient.

## 4. Failure Model

The comparison use case returns no partial result. Missing history becomes 404;
an invalid provider response or persistent upstream 5xx becomes 502; missing
configuration, rate limiting, timeout, or network unavailability becomes 503.
HTTP 4xx responses are never retried. Network and 5xx failures have at most one
retry. Raw bodies, URLs containing keys, and provider exceptions never appear
in the public error DTO.

Application startup does not require provider credentials. This keeps local
development, Flyway migration, health checks, and Swagger usable without
silently weakening financial correctness.

## 5. Precision and Representation

Domain calculation uses `BigDecimal`, `MathContext.DECIMAL128`, and scale-18
`HALF_UP` division. Ranking compares unrounded final values. API mapping alone
rounds Toman values to whole numbers, return percentages to scale 2, and asset
quantities to scale 18. All decimal JSON fields are strings.

Provider selection, date semantics, licensing conditions, and operational lower
boundary are maintained in `DATA-SOURCES.md`; formulas remain authoritative in
`CALCULATION-RULES.md`.
