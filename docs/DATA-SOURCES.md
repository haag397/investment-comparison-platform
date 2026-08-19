# Investment Hindsight — Data Sources

## 1. Status and Selection Policy

No real market-data provider has been selected for the MVP yet.

Provider names and endpoints remain `TBD` until their accuracy, historical
coverage, stability, request limits, and terms of use have been reviewed. Do not
select or imply a provider merely to complete an implementation.

Application and domain code must depend on provider-independent capabilities.
Provider-specific URLs, symbols, payloads, and exceptions belong only in
infrastructure adapters.

---

## 2. Required Data-Series Registry

Every selected provider entry must document all columns below before its adapter
is considered ready.

| Series | Provider | Endpoint | Provider symbol | Unit | Provider timezone | Daily price type | Rate limit | Terms of use | Earliest available date |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| BTC/USD | TBD | TBD | TBD | USD per BTC | UTC | Daily close | TBD | TBD | TBD |
| ETH/USD | TBD | TBD | TBD | USD per ETH | UTC | Daily close | TBD | TBD | TBD |
| SOL/USD | TBD | TBD | TBD | USD per SOL | UTC | Daily close | TBD | TBD | TBD |
| XAU/USD | TBD | TBD | TBD | USD per troy ounce | TBD | Provider daily reference; close/fixing TBD | TBD | TBD | TBD |
| USD/Toman | TBD | TBD | TBD | Toman per USD | TBD | Provider daily reference; exact type TBD | TBD | TBD | TBD |

`TBD` values must not be filled until verified against provider documentation
and applicable terms.

---

## 3. Series Definitions

### Cryptocurrency

BTC, ETH, and SOL use USD-quoted daily close values in UTC. Provider values must
be normalized without silently changing the meaning of the provider's daily
observation.

### Global Gold

`XAU` means the global spot gold price in US dollars for one troy ounce:

```text
XAU/USD = USD per troy ounce
```

Gold futures, gold ETFs, and Iranian domestic gold prices are excluded. The
provider's daily reference value is used; its exact definition, such as close
or fixing, must replace the corresponding `TBD` after provider selection.

### USD/Toman

The required series is the Iranian free-market rate:

```text
USD_TOMAN = number of Toman required to buy one US dollar
```

Official or government rates are not acceptable for this product behavior. The
adapter must record whether the provider reports Rial or Toman. A Rial value is
normalized as follows:

```text
Toman = Rial / 10
```

USDT/Toman is not equivalent to USD/Toman by default. It may be introduced only
as an explicitly approved and documented proxy, including its limitations.

---

## 4. Dates, Timezones, and Provenance

User dates are Gregorian dates interpreted in `Asia/Tehran`.

Each normalized value must retain:

- series or asset identifier
- value and quote currency/unit
- `requestedDate`
- `effectiveDate`
- `provider`
- `priceType`
- `providerTimezone`
- provider precision
- retrieval timestamp

The provider's timezone and daily-price definition are metadata and must not be
discarded or relabeled during normalization.

---

## 5. Previous-Date Resolution

If an exact value is unavailable, use the nearest previous observation only
within the following maximum calendar-day window:

| Series | Maximum fallback |
| --- | ---: |
| BTC/USD, ETH/USD, SOL/USD | 2 days |
| XAU/USD | 7 days |
| USD/Toman | 7 days |

These limits must be configurable per series. A value outside the configured
window is unavailable and must not be used.

---

## 6. Provider Runtime Policy

The MVP provider policy is:

- connection timeout: 3 seconds
- response/read timeout: 5 seconds
- at most one retry for temporary failures, timeouts, and HTTP 5xx responses
- no retry for HTTP 4xx responses
- honor each provider's documented rate limit
- cache valid normalized observations
- no automatic fallback to a second provider
- do not combine data from different providers unless a future design explicitly permits it

Provider-specific failures must be mapped to stable application errors. Raw
provider exceptions and response bodies must not be exposed through the API.

---

## 7. Persistence Scope

Only valid normalized historical observations and their source metadata may be
cached or persisted. Comparison requests, calculated results, and user
information are not stored in the MVP.

The earliest accepted comparison date is configuration derived from the
intersection of historical coverage across every active provider. It cannot be
finalized until all required provider entries above have verified earliest
available dates.
