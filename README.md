# Investment Hindsight

Spring Boot backend that compares what a Toman amount would be worth after
holding Toman or hypothetically buying BTC, ETH, SOL, or global spot gold
(XAU/USD) between two historical dates. The calculation includes the historical
free-market USD/Toman rate and returns a complete ranked result for all five
choices.

The MVP is a Java 21 modular monolith. It contains no frontend, authentication,
user storage, trade execution, or generated market data.

## Prerequisites

- Java 21
- Maven 3.9+
- PostgreSQL 16, local or through Docker Compose
- three appropriately licensed provider accounts for a successful comparison
- Docker with Compose v2 only for containerized operation

## Configuration

The application imports a project-root `.env` file directly; an IntelliJ
EnvFile plugin is not required. Create the local file once:

```bash
cp .env.example .env
```

Core variables:

| Variable | Purpose | Required for |
| --- | --- | --- |
| `DB_URL` | PostgreSQL JDBC URL | startup |
| `DB_USERNAME`, `DB_PASSWORD` | PostgreSQL credentials | startup |
| `COINGECKO_API_KEY` | CoinGecko Pro key | BTC, ETH, SOL history |
| `TWELVE_DATA_API_KEY` | Twelve Data key | XAU/USD history |
| `NAVASAN_API_KEY` | Navasan key | free-market USD history |
| `NAVASAN_VALUE_UNIT` | exact `RIAL` or `TOMAN` | safe normalization of the Navasan feed |
| `MARKET_DATA_EARLIEST_DATE` | accepted lower date, ISO format | optional override; default `2020-05-11` |

No provider key is required merely to build or start the application. If a
comparison needs uncached data and its provider is not configured, the API
returns `503 MARKET_DATA_SERVICE_UNAVAILABLE`.

### Provider accounts and licences

- Obtain CoinGecko credentials from [CoinGecko API pricing](https://www.coingecko.com/en/api/pricing). The custom-range OHLC endpoint is paid-only; use Analyst or a higher/custom plan for the configured historical range and confirm commercial rights.
- Obtain Twelve Data credentials from [Twelve Data pricing](https://twelvedata.com/pricing). Public production use requires a Business plan (Venture or higher), XAU/USD entitlement, and any required external-display approval.
- Obtain a Navasan key from the contact method on the [Navasan API page](https://www.navasan.tech/en/api/). Confirm both product-use rights and whether the subscribed `usd_sell` feed is Rial or Toman before setting `NAVASAN_VALUE_UNIT`.

See [docs/DATA-SOURCES.md](docs/DATA-SOURCES.md) for endpoint definitions,
limits, coverage, rejected alternatives, and outstanding provider conditions.

## Run without Docker (including IntelliJ IDEA)

Create a local database as a PostgreSQL administrator:

```sql
CREATE USER investment_hindsight WITH PASSWORD 'investment_hindsight';
CREATE DATABASE investment_hindsight OWNER investment_hindsight;
```

Set matching values in `.env`:

```dotenv
DB_URL=jdbc:postgresql://localhost:5432/investment_hindsight
DB_USERNAME=investment_hindsight
DB_PASSWORD=investment_hindsight
```

Then either run:

```bash
mvn spring-boot:run
```

or open the directory as a Maven project in IntelliJ, select Java 21, make the
project root the run configuration's working directory, and run
`com.investmenthindsight.InvestmentHindsightApplication`. Flyway applies schema
migrations automatically.

## Run with Docker

To use only containerized PostgreSQL while running Java locally:

```bash
docker compose up -d postgres
mvn spring-boot:run
```

To build and run the complete stack:

```bash
mvn -DskipTests clean package
docker compose up --build -d
```

Compose reads `.env`. Its app container uses the Compose PostgreSQL hostname,
so no manual JDBC URL change is needed. Stop containers with:

```bash
docker compose down
```

`docker compose down -v` also permanently removes the development database.

## API

Health:

```bash
curl http://localhost:8080/api/v1/health
```

```json
{"status":"UP"}
```

Historical comparison:

```bash
curl -X POST http://localhost:8080/api/v1/comparisons \
  -H 'Content-Type: application/json' \
  -d '{"amount":"100000000","startDate":"2025-01-01","endDate":"2025-08-01"}'
```

A successful response contains all five assets, sorted by unrounded final Toman
value, with competition ranks and provenance for every market-data input:

```json
{
  "amount": "100000000",
  "startDate": "2025-01-01",
  "endDate": "2025-08-01",
  "results": [
    {
      "asset": "BTC",
      "initialValueToman": "100000000",
      "finalValueToman": "...",
      "profitOrLossToman": "...",
      "returnPercentage": "...",
      "rank": 1,
      "calculationDetails": {
        "assetQuantity": "...",
        "startAssetPriceUsd": "...",
        "endAssetPriceUsd": "...",
        "startUsdTomanRate": "...",
        "endUsdTomanRate": "...",
        "assetStartPriceDate": "2025-01-01",
        "assetEndPriceDate": "2025-08-01",
        "exchangeRateStartDate": "2025-01-01",
        "exchangeRateEndDate": "2025-08-01",
        "marketData": {"assetStart": {"provider": "COINGECKO"}}
      }
    }
  ]
}
```

Ellipses abbreviate real provider-derived values and the remaining four assets;
they are not application output or fixture data. The authoritative full shape
is in [docs/API-CONTRACT.md](docs/API-CONTRACT.md).

OpenAPI JSON and Swagger UI:

```text
http://localhost:8080/v3/api-docs
http://localhost:8080/swagger-ui.html
```

## Build

```bash
mvn -DskipTests clean package
```

Automated tests and test tooling are intentionally absent per the current
project decision.

## Package structure

```text
com.investmenthindsight
├── api
│   ├── comparison   HTTP contract and response mapping
│   ├── error        stable errors and trace IDs
│   └── health       liveness endpoint
├── application      validation, use-case orchestration, and ports
├── domain
│   ├── model        provider-independent financial/data models
│   └── service      calculation and ranking rules
└── infrastructure
    ├── config        application/provider configuration
    ├── marketdata    cache-first gateway
    ├── persistence   PostgreSQL repository
    └── provider      real external API adapters
```

Only normalized historical observations and provenance are persisted. Requests,
calculated comparisons, users, and secrets are not stored.
