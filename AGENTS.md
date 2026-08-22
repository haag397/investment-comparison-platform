# Investment Hindsight — Codex Instructions

## 1. Project Context

Investment Hindsight is a web application for comparing historical investment outcomes.

The MVP answers one primary question:

> If I had X Toman on a past date, how much would that money be worth on another date if I had kept it as Toman or invested it in Bitcoin, Ethereum, Solana, or global gold?

The application compares all supported options and ranks them by performance.

For detailed business behavior, read:

- `docs/BUSINESS.md`
- `docs/CALCULATION-RULES.md`
- `docs/DATA-SOURCES.md`
- `docs/API-CONTRACT.md`

Business rules defined in those documents are authoritative.

Do not invent financial rules when requirements are unclear.

---

## 2. MVP Scope

The MVP supports only:

- Toman cash
- Bitcoin (`BTC`)
- Ethereum (`ETH`)
- Solana (`SOL`)
- Global Gold (`XAU`)

Do not implement additional assets unless explicitly requested.

The following are outside the current MVP:

- Iranian gold
- Iranian coins
- USD as a standalone investment
- silver
- copper
- Top-N cryptocurrency portfolios
- fixed-income funds
- gold funds
- stocks
- DCA
- portfolio rebalancing
- inflation-adjusted return
- user accounts
- authentication

These may be added later.

Do not design unnecessary functionality for them now.

The current delivery scope is backend and REST API only. Do not scaffold or
implement a frontend until its technology and scope are explicitly decided.

---

## 3. Technology Stack

Use:

- Java 21
- Spring Boot 3.x
- Maven
- PostgreSQL
- Flyway
- Docker
- Docker Compose
- REST APIs
- OpenAPI / Swagger

Use the existing project dependencies and conventions when they already provide an appropriate solution.

Do not add new libraries without a clear need.

---

## 4. Architecture

The project is intended to evolve toward a microservice architecture.

For the MVP, keep service boundaries simple and avoid unnecessary distributed-system complexity.

Initial logical responsibilities:

### Market Data

Responsible for:

- historical cryptocurrency prices
- historical global gold prices
- historical USD/Toman exchange rates
- asset metadata
- normalization of external market data

### Calculation

Responsible for:

- historical investment simulations
- Toman-based return calculations
- profit/loss calculations
- return percentages
- comparison and ranking

### API

Responsible for:

- exposing REST endpoints
- validating API input
- mapping requests and responses

Business logic must not be implemented in controllers.

---

## 5. Layering

Prefer clear separation between:

- API
- Application
- Domain
- Infrastructure

Controllers should remain thin.

Repositories must not contain business logic.

External API clients must not contain investment calculation logic.

Domain and calculation logic must not depend on HTTP-specific classes.

Avoid unnecessary abstractions and over-engineering.

---

## 6. Supported Assets

Use clear internal identifiers for MVP assets:

```text
TOMAN
BTC
ETH
SOL
XAU
```

Where:

- `TOMAN` means holding cash in Toman.
- `BTC` means Bitcoin.
- `ETH` means Ethereum.
- `SOL` means Solana.
- `XAU` means global spot gold priced in USD per troy ounce.

Do not introduce additional asset types without an explicit requirement.

---

## 7. Financial Calculations

All monetary and price calculations MUST use `BigDecimal`.

Never use `float` or `double` for financial calculations.

Use `MathContext.DECIMAL128` for intermediate calculations. Division uses scale
18 with `RoundingMode.HALF_UP`. Asset quantity uses scale 18. At the API/display
boundary, round Toman final value and profit/loss to whole numbers and return
percentage to scale 2, all with `HALF_UP`.

Rank using unrounded calculated values, never display-rounded values.

Do not silently lose precision.

Detailed formulas belong in:

`docs/CALCULATION-RULES.md`

---

## 8. Toman Is the Base Currency

The MVP is designed from the perspective of a user whose initial capital is in Toman.

Input amount is expressed in Toman.

Final results are expressed in Toman.

Assets priced in USD require historical USD/Toman exchange rates for both the start date and end date.

Do not calculate only USD-based asset returns and present them as Toman returns.

---

## 9. Market Data Isolation

External market-data providers must be isolated from business logic.

Do not place provider-specific behavior inside calculation logic.

Examples of external data:

- BTC/USD historical price
- ETH/USD historical price
- SOL/USD historical price
- XAU/USD historical price
- USD/Toman historical exchange rate

Provider-specific responses must be converted to internal application/domain models.

The rest of the application should not depend on provider-specific JSON structures, URLs, or naming conventions.

---

## 10. Historical Data

Historical market data should be stored locally when appropriate.

Before requesting historical data from an external provider:

1. Check whether the required data already exists locally.
2. If available, use the local value.
3. Otherwise fetch it from the configured provider.
4. Normalize the provider response.
5. Persist the normalized historical data.
6. Return the normalized value.

Historical data must include enough information to identify:

- asset
- price
- quote currency
- requested date
- effective price date
- source/provider
- price type
- provider timezone

---

## 11. Missing Historical Dates

Markets may not provide a price for every requested date.

Never invent a historical price.

The system must distinguish between:

- requested date
- actual/effective date used for the price

Date-resolution behavior must follow `docs/CALCULATION-RULES.md`.

If no acceptable historical price can be resolved, return a meaningful application error.

Use the nearest previous value only within these configurable initial limits:

- cryptocurrency: 2 calendar days
- global gold: 7 calendar days
- USD/Toman: 7 calendar days

The comparison is all-or-nothing. If any required series is unavailable, return
an error identifying it; do not return a partial result or partial ranking.

---

## 12. External Providers

External providers must be replaceable.

Prefer abstractions around capabilities rather than provider names in business code.

For example, business logic should request:

```text
historical price for BTC on date X
```

rather than:

```text
call provider Y endpoint Z
```

Provider implementations belong in the infrastructure layer.

API keys and credentials must never be hard-coded.

Use configuration/environment variables for secrets.

Never commit secrets to the repository.

Real providers and endpoints may be used only after accuracy, stability,
coverage, rate limits, and terms are reviewed and recorded in
`docs/DATA-SOURCES.md`. That registry contains the current selections and any
licensing or data-definition conditions. Do not invent or assume a provider.

Provider clients use a 3-second connection timeout and a 5-second response
timeout. Retry at most once for temporary failures, timeouts, and HTTP 5xx;
never retry HTTP 4xx. Honor provider rate limits, cache valid normalized data,
do not implement multi-provider fallback, and do not combine provider datasets.

---

## 13. Database

Use PostgreSQL.

Use Flyway for database schema migrations.

Never rely on manual database schema changes.

Persistence entities must not be exposed directly through public APIs.

Use appropriate API DTOs.

Keep database design focused on current MVP requirements.

Do not create tables for future features unless they are currently needed.

Do not persist comparison requests, calculated results, or user information.
Only normalized historical market data and its provider metadata may be cached
or persisted for the MVP.

---

## 14. API Design

Use versioned REST APIs.

The main MVP operation is historical comparison.

Example:

```text
POST /api/v1/comparisons
```

Example request:

```json
{
  "amount": "100000000",
  "startDate": "2025-08-19",
  "endDate": "2026-08-19"
}
```

The API should compare all currently supported assets.

Do not require the user to submit a separate request for each asset.

Responses should provide enough information for the frontend to display and rank results.

All financial and decimal API fields must be JSON strings. Dates use ISO-8601
`YYYY-MM-DD`. Follow the complete contract in `docs/API-CONTRACT.md`.

Input dates are Gregorian dates interpreted in `Asia/Tehran`. The amount must
be a positive whole number of Toman no greater than
`1,000,000,000,000,000`. Reject future dates, ranges longer than 10 years, and
dates before the configurable common provider-history boundary.

---

## 15. Error Handling

Use consistent application/API errors.

Errors should have stable machine-readable codes.

Examples:

```text
INVALID_DATE_RANGE
INVALID_AMOUNT
HISTORICAL_PRICE_NOT_FOUND
EXCHANGE_RATE_NOT_FOUND
MARKET_DATA_PROVIDER_ERROR
```

Use the documented HTTP mapping: `400` for invalid input, `404` for historical
data absent inside the allowed fallback window, `502` for an invalid provider
response, and `503` for temporary market-data unavailability. Error responses
contain `code`, `message`, `details`, `timestamp`, and `traceId`.

Do not expose internal stack traces through public APIs.

Do not expose provider-specific exceptions directly to clients.

---

## 16. Code Quality

Follow these rules:

- Prefer small, focused classes.
- Use meaningful names.
- Use constructor injection.
- Do not use field injection.
- Keep controllers thin.
- Keep business logic out of repositories.
- Keep domain logic out of external clients.
- Avoid God classes.
- Avoid premature abstractions.
- Avoid premature optimization.
- Prefer readability over cleverness.
- Use `BigDecimal` for financial values.
- Do not hard-code credentials.
- Do not duplicate financial calculation rules.

Lombok may be used for ordinary boilerplate when it improves readability.

Avoid using Lombok `@Data` blindly on persistence or domain models.

---

## 17. Testing Policy

Automated tests are NOT required during the current MVP development phase.

Do not create:

- unit tests
- integration tests
- Testcontainers configuration
- test fixtures

unless explicitly requested.

Keep production code structured so automated tests can be added later without major refactoring.

Testing will be introduced in a later development phase.

---

## 18. Documentation

Keep these documents aligned with implementation:

```text
docs/BUSINESS.md
docs/CALCULATION-RULES.md
docs/ARCHITECTURE.md
docs/DATA-SOURCES.md
docs/API-CONTRACT.md
docs/ROADMAP.md
```

If implementation changes a documented business rule or architecture decision, update the relevant document.

Do not silently change business behavior only in source code.

---

## 19. Development Workflow

For substantial tasks:

1. Read this `AGENTS.md`.
2. Read the relevant documents under `docs/`.
3. Inspect the existing implementation.
4. Follow existing project conventions where appropriate.
5. Determine the smallest implementation required for the task.
6. Implement only the requested scope.
7. Run compilation/build checks relevant to the change.
8. Fix compilation or build failures caused by the change.
9. Update documentation when necessary.
10. Report what changed and any unresolved issues.

Do not implement unrelated future features.

---

## 20. Definition of Done

A development task is complete when:

- the requested behavior is implemented
- the project compiles successfully
- relevant configuration is valid
- database migrations are included when required
- public API contracts are coherent
- relevant documentation is updated
- no unrelated feature has been introduced

Automated tests are currently NOT part of the Definition of Done.

---

## 21. Current Product Priority

Prioritize, in this order:

1. correctness of historical data
2. correctness of Toman-based calculations
3. clear business rules
4. simple maintainable architecture
5. usable API contracts
6. performance optimization

Do not sacrifice calculation correctness for additional features.

The MVP should remain small.

---

## 22. Approved Market Definitions

Use:

```text
XAU/USD = USD per troy ounce of global spot gold
USD_TOMAN = number of Toman required to buy one US dollar
```

USD/Toman must represent the Iranian free-market rate. If the selected source
reports Rial, normalize with `Toman = Rial / 10`. Do not equate USDT/Toman with
USD/Toman unless it is explicitly approved and documented as a proxy.

Cryptocurrency daily prices are UTC daily closes. Gold and exchange-rate values
use the selected provider's daily reference definitions recorded in
`docs/DATA-SOURCES.md`.

Each market-data input independently carries `requestedDate`, `effectiveDate`,
`provider`, `priceType`, and `providerTimezone`. Do not collapse asset-price and
exchange-rate provenance into one general effective start or end date. Toman
cash has no external provider provenance.

Exact ties use competition ranking (`1, 1, 3`). Order tied assets by asset code
ascending only to make display deterministic.
