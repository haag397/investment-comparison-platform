# Investment Hindsight — Data Sources

## 1. Selection Status

The MVP has one adapter per required data family. The choices deliberately use
documented APIs rather than scraping:

| Series | Adapter | Production condition |
| --- | --- | --- |
| BTC/USD, ETH/USD, SOL/USD | CoinGecko Pro | Paid plan with commercial use and sufficient history; Analyst or higher for the current lower boundary |
| XAU/USD | Twelve Data | Business plan (Venture or higher) with XAU/USD entitlement and external-display rights |
| USD/Toman | Navasan | API subscription plus written confirmation of product-use rights and the account feed's Rial/Toman unit |

An API key alone does not prove that a subscription permits public/commercial
display. Deployment owners must retain evidence of the applicable licence.
Without all three configured providers the application still starts, migrates
the database, exposes health/Swagger, and returns a provider-independent `503`
from the comparison endpoint. It never substitutes generated data.

## 2. Normalized Series Registry

| Series | Provider endpoint and symbol | Normalized unit | Date/time and daily value | Published limits and coverage |
| --- | --- | --- | --- | --- |
| BTC/USD | CoinGecko Pro `GET /api/v3/coins/bitcoin/ohlc/range`, `interval=daily` | USD per BTC | OHLC candle close; timestamp is the candle close time; UTC | Custom-range OHLC is paid-only. Analyst advertises 500 requests/minute and historical daily data from 2013, subject to coin availability. |
| ETH/USD | CoinGecko Pro `GET /api/v3/coins/ethereum/ohlc/range`, `interval=daily` | USD per ETH | Same as BTC/USD | Same as BTC/USD. |
| SOL/USD | CoinGecko Pro `GET /api/v3/coins/solana/ohlc/range`, `interval=daily` | USD per SOL | Same as BTC/USD | Same plan limit; actual SOL history begins much later than 2013. The operational lower boundary is `2020-05-11`. |
| XAU/USD | Twelve Data `GET /time_series`, `symbol=XAU/USD`, `interval=1day` | USD per troy ounce | Provider daily OHLC `close`; effective date is the returned `datetime`; timezone is taken from provider metadata | Maximum 5,000 points/request. History varies by instrument and must be verified with `/earliest_timestamp`. Commodities require at least the appropriate entitlement. |
| USD/Toman | Navasan `GET /ohlcSearch/`, `item=usd_sell` | Toman required for one USD | Tehran free-market sell daily `close`; Unix timestamp interpreted in `Asia/Tehran` | Free: 120 calls/month, two-hour updates. Standard: 42/hour, 1,000/day, 30,000/month. Gold: 3,000/day, 90,000/month. Archive examples confirm 2019 data but no formal earliest-date guarantee is published. |

Sources checked on 2026-08-19:

- [CoinGecko custom-range OHLC reference](https://docs.coingecko.com/reference/coins-id-ohlc-range)
- [CoinGecko plan comparison](https://www.coingecko.com/en/api/pricing)
- [CoinGecko API terms](https://www.coingecko.com/en/api_terms)
- [Twelve Data API documentation](https://twelvedata.com/docs)
- [Twelve Data historical-data guidance](https://support.twelvedata.com/en/articles/5656039-how-to-get-historical-prices)
- [Twelve Data commercial and personal usage](https://support.twelvedata.com/en/articles/5332349-commercial-and-personal-usage)
- [Twelve Data commodities catalogue](https://twelvedata.com/commodities)
- [Navasan API and plans](https://www.navasan.tech/en/api/)
- [Navasan OHLC/API guide](https://www.navasan.tech/en/api/webserviceguide/)

## 3. Selection Rationale and Rejected Options

CoinGecko provides one stable, documented ID-based interface for all three
cryptocurrencies and an explicit daily OHLC close. Its pricing page marks paid
plans as commercially licensed. Basic provides only two years of history, so it
does not cover the configured 2020 boundary; Analyst or a higher/custom plan is
required. The terms permit charging for an application incorporating the API,
but prohibit reselling or redistributing API access itself.

Twelve Data exposes `XAU/USD` directly as a commodity and supports bounded
historical `1day` OHLC queries. Individual plans are only for personal,
internal, non-commercial, development, or test use. A user-facing production
deployment therefore requires a Business plan and any additional approval the
provider identifies. Redistribution needs a separate agreement.

Navasan exposes a machine API, an OHLC archive, and `usd_sell`, documented as
Tehran USD sell rather than USDT. HTTPS was verified even though examples in
the guide use HTTP. The public English product page says values are IRR, while
its 2019 examples numerically resemble Toman. Because silently choosing either
unit can create a 10x error, `NAVASAN_VALUE_UNIT` has no default and must be set
to `RIAL` or `TOMAN` only after checking the subscribed feed with Navasan. When
set to `RIAL`, the adapter performs `Toman = Rial / 10`. Public documentation
does not state redistribution/commercial-display rights clearly; obtain written
confirmation before public production use.

Coinbase Exchange was rejected despite a technically suitable candle endpoint:
its Market Data Terms restrict common external application/redistribution uses
without written consent. Alpha Vantage was rejected because its standard/free
licence is personal and non-commercial and a separate commercial agreement is
needed. Neither is used as a silent fallback.

## 4. Resolution and Provenance

User dates are Gregorian dates interpreted in `Asia/Tehran`. A normalized row
retains the series, exact decimal, quote unit, requested/effective dates,
provider, price type, provider timezone, and retrieval timestamp.

If the exact date is absent, the closest previous observation is accepted only
inside these calendar-day windows:

| Series | Maximum fallback |
| --- | ---: |
| BTC/USD, ETH/USD, SOL/USD | 2 days |
| XAU/USD | 7 days |
| USD/Toman | 7 days |

There is no next-date lookup and no cross-provider fallback. The configured
minimum (`MARKET_DATA_EARLIEST_DATE`, default `2020-05-11`) reflects SOL's
current practical boundary. Before production, verify it against the exact
CoinGecko, Twelve Data, and Navasan subscriptions and move it forward if their
coverage intersection is later.

## 5. Runtime Policy

- connect timeout: 3 seconds
- response timeout: 5 seconds
- at most two attempts total (one retry) for network failures and HTTP 5xx
- no retry for HTTP 4xx; `429` becomes service-unavailable
- one bounded provider request per missing series/date; cached rows avoid repeat calls
- provider response shape, positive numeric value, date direction, and fallback window are validated
- no raw response, provider exception, URL containing a key, or key is returned by the public API

Only normalized historical observations and source metadata are persisted.
Comparison inputs, outputs, users, and credentials are never stored.
