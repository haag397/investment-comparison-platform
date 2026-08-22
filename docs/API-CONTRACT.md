# Investment Hindsight — MVP API Contract

## 1. Scope

The current product surface is a backend REST API. Frontend scaffolding,
technology selection, and UI design are outside the current MVP phase.

All endpoints are versioned under `/api/v1`.

---

## 2. Create a Historical Comparison

```text
POST /api/v1/comparisons
Content-Type: application/json
```

The operation calculates a result for all of `TOMAN`, `BTC`, `ETH`, `SOL`, and
`XAU`. It does not persist the request or response.

### Request

```json
{
  "amount": "100000000",
  "startDate": "2025-08-19",
  "endDate": "2026-08-19"
}
```

| Field | Type | Rules |
| --- | --- | --- |
| `amount` | string | Digits only; positive whole Toman; maximum `1000000000000000` |
| `startDate` | string | Gregorian ISO-8601 date `YYYY-MM-DD`; not future; not earlier than configured minimum (default `2020-05-11`) |
| `endDate` | string | Gregorian ISO-8601 date `YYYY-MM-DD`; after start; not future; range at most 10 years |

Dates are interpreted in `Asia/Tehran`.

### Successful response

HTTP `200 OK`

```json
{
  "amount": "100000000",
  "startDate": "2025-08-19",
  "endDate": "2026-08-19",
  "results": [
    {
      "asset": "BTC",
      "initialValueToman": "100000000",
      "finalValueToman": "153250000",
      "profitOrLossToman": "53250000",
      "returnPercentage": "53.25",
      "rank": 1,
      "calculationDetails": {
        "assetQuantity": "0.027777777777777778",
        "startAssetPriceUsd": "60000.00",
        "endAssetPriceUsd": "75000.00",
        "startUsdTomanRate": "60000.00",
        "endUsdTomanRate": "73560.00",
        "assetStartPriceDate": "2025-08-19",
        "assetEndPriceDate": "2026-08-19",
        "exchangeRateStartDate": "2025-08-19",
        "exchangeRateEndDate": "2026-08-19",
        "marketData": {
          "assetStart": {
            "requestedDate": "2025-08-19",
            "effectiveDate": "2025-08-19",
            "provider": "COINGECKO",
            "priceType": "DAILY_CLOSE",
            "providerTimezone": "UTC"
          },
          "assetEnd": {
            "requestedDate": "2026-08-19",
            "effectiveDate": "2026-08-19",
            "provider": "COINGECKO",
            "priceType": "DAILY_CLOSE",
            "providerTimezone": "UTC"
          },
          "exchangeRateStart": {
            "requestedDate": "2025-08-19",
            "effectiveDate": "2025-08-19",
            "provider": "NAVASAN",
            "priceType": "DAILY_CLOSE",
            "providerTimezone": "Asia/Tehran"
          },
          "exchangeRateEnd": {
            "requestedDate": "2026-08-19",
            "effectiveDate": "2026-08-19",
            "provider": "NAVASAN",
            "priceType": "DAILY_CLOSE",
            "providerTimezone": "Asia/Tehran"
          }
        }
      }
    },
    {
      "asset": "TOMAN",
      "initialValueToman": "100000000",
      "finalValueToman": "100000000",
      "profitOrLossToman": "0",
      "returnPercentage": "0.00",
      "rank": 5,
      "calculationDetails": null
    }
  ]
}
```

The example abbreviates the results array; a successful response always
contains all five supported assets. Market values in the example are
illustrative. Provider names show the selected adapters but do not claim that
the illustrated values came from a real request.

All financial and decimal values are JSON strings. `rank` is an integer. Dates
are ISO-8601 `YYYY-MM-DD` strings. Effective date fields identify the actual
observation used; the nested provenance objects preserve both requested and
effective dates and the provider metadata.

Results are ordered by calculated final Toman value descending. Exact unrounded
ties share a competition rank (`1, 1, 3`) and are ordered by asset code ascending.

---

## 3. All-or-Nothing Behavior

A successful response is never partial. If any required price or USD/Toman rate
is unavailable after previous-date resolution, the request fails and identifies
the unavailable series. No partial ranking is returned.

---

## 4. Error Response

```json
{
  "code": "HISTORICAL_DATA_NOT_FOUND",
  "message": "Required historical market data is unavailable.",
  "details": {
    "unavailableSeries": ["XAU/USD"],
    "requestedDate": "2026-08-19"
  },
  "timestamp": "2026-08-19T10:30:00Z",
  "traceId": "01K2EXAMPLETRACEID"
}
```

Every error response contains:

- `code`: stable machine-readable code
- `message`: safe human-readable summary
- `details`: structured context; an empty object when no details apply
- `timestamp`: ISO-8601 timestamp
- `traceId`: request correlation identifier

Internal stack traces, secrets, raw provider responses, and provider-specific
exceptions must not be exposed.

---

## 5. HTTP Status and Error Codes

| HTTP status | Meaning | Representative codes |
| ---: | --- | --- |
| `200` | Complete comparison succeeded | — |
| `400` | Request validation failed | `INVALID_AMOUNT`, `INVALID_DATE_RANGE`, `FUTURE_DATE`, `DATE_BEFORE_SUPPORTED_RANGE` |
| `404` | No acceptable historical value exists inside the configured fallback window | `HISTORICAL_PRICE_NOT_FOUND`, `EXCHANGE_RATE_NOT_FOUND`, `HISTORICAL_DATA_NOT_FOUND` |
| `502` | A provider responded but its response was invalid or an upstream 5xx persisted after retry | `MARKET_DATA_PROVIDER_ERROR` |
| `503` | Market-data service is temporarily unavailable, including exhausted timeout/retry | `MARKET_DATA_SERVICE_UNAVAILABLE` |

Missing provider credentials or an unset `NAVASAN_VALUE_UNIT` also produce
`503 MARKET_DATA_SERVICE_UNAVAILABLE`. Startup and health do not require these
credentials; a complete comparison does.

Validation failures may include field-level entries in `details`. Historical
data failures must identify the unavailable series and requested date wherever
known.

---

## 6. Representation and Rounding

- calculations use `BigDecimal` and `MathContext.DECIMAL128`
- division uses scale 18 and `RoundingMode.HALF_UP`
- asset quantity is returned with scale 18
- displayed final Toman value and Toman profit/loss are whole numbers rounded `HALF_UP`
- displayed return percentage has scale 2 and is rounded `HALF_UP`
- ranking uses the calculated value before display rounding

The authoritative formulas and date-resolution behavior are defined in
`CALCULATION-RULES.md`.
