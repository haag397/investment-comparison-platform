# Investment Hindsight — Business Specification

## 1. Product Idea

Investment Hindsight helps users understand the outcome of historical investment decisions.

The product answers:

> If I had a certain amount of Toman at a specific date in the past, what would it be worth at another date if I had kept the money as Toman or invested it in another asset?

The MVP focuses on a small number of globally traded assets.

---

## 2. Primary User Scenario

A user provides:

- an initial amount in Toman
- a start date
- an end date

Example:

```text
Initial Amount: 100,000,000 Toman
Start Date: 2025-08-19
End Date: 2026-08-19
```

The system compares the outcome across all supported investment options.

---

## 3. MVP Investment Options

The MVP supports:

### Toman Cash

The user keeps the original money in Toman.

No nominal interest or investment return is applied.

### Bitcoin

Symbol:

```text
BTC
```

Historical BTC/USD prices are used.

### Ethereum

Symbol:

```text
ETH
```

Historical ETH/USD prices are used.

### Solana

Symbol:

```text
SOL
```

Historical SOL/USD prices are used.

### Global Gold

Internal symbol:

```text
XAU
```

`XAU` means the global spot gold price in US dollars for one troy ounce:

```text
XAU/USD = USD per troy ounce
```

Gold futures, gold ETFs, and Iranian domestic gold prices are outside the MVP.

The selected provider's published daily reference value is used. Whether that
value is a close, fixing, or another daily reference must be recorded in
`DATA-SOURCES.md` after a provider is selected.

---

## 4. Comparison Behavior

The user does not need to select one individual investment option.

For every comparison request, the system evaluates all supported MVP options:

```text
TOMAN
BTC
ETH
SOL
XAU
```

The purpose of the product is comparison.

---

## 5. Example User Experience

Input:

```text
Amount:
100,000,000 Toman

Start:
2025-08-19

End:
2026-08-19
```

Conceptual result:

```text
Bitcoin       → final value
Ethereum      → final value
Solana        → final value
Global Gold   → final value
Toman         → 100,000,000 Toman
```

Results are ranked from highest final value to lowest final value.

---

## 6. Result Information

For each investment option, the result should eventually provide:

- asset
- initial Toman value
- final Toman value
- absolute profit or loss
- percentage return
- ranking

For invested assets, the result must also provide enough information to explain
the calculation, including:

- start asset price
- end asset price
- start USD/Toman rate
- end USD/Toman rate
- amount/quantity of asset theoretically purchased
- the requested and effective date of each market-data input
- the provider, price type, and provider timezone of each market-data input

A single general `effectiveStartDate` or `effectiveEndDate` is not sufficient.
At minimum, the effective dates of the following inputs must be distinguishable:

- asset start price
- asset end price
- USD/Toman start rate
- USD/Toman end rate

Toman cash has no external price, provider, or provider effective date.

The API should retain enough information for the frontend to explain how the result was calculated.

---

## 7. Toman Baseline

Toman acts as the baseline investment option.

For the MVP:

```text
100,000,000 Toman
→ held as cash
→ 100,000,000 Toman
```

Therefore:

```text
Nominal profit = 0
Nominal return = 0%
```

Inflation and purchasing-power loss are NOT included in the MVP.

This means the result represents nominal Toman value, not real purchasing power.

---

## 8. Foreign Asset Perspective

BTC, ETH, SOL and global gold are priced in USD for the purpose of the MVP.

The user, however, starts and ends with Toman.

Therefore the investment journey is conceptually:

```text
Toman
↓
USD using historical start-date exchange rate
↓
Asset
↓
USD using historical end-date asset price
↓
Toman using historical end-date exchange rate
```

This means the product measures the return from the perspective of a Toman-based investor.

USD asset return alone is not sufficient.

For the MVP, the exchange-rate series is defined as:

```text
USD_TOMAN = number of Toman required to buy one US dollar
```

The free-market rate intended for an Iranian user must be used, not an official
or government rate. A source value expressed in Rial must be normalized using:

```text
Toman = Rial / 10
```

USDT/Toman must not be treated as USD/Toman unless it is explicitly documented
as a proxy. The MVP does not assume that the two are equivalent.

---

## 9. Ranking

All investment options should be comparable using their final Toman value.

Example conceptual ranking:

```text
1. BTC
2. XAU
3. SOL
4. ETH
5. TOMAN
```

The actual ranking must always come from calculated historical data.

Do not hard-code preferred assets or rankings.

If two options have exactly equal unrounded calculated final Toman values, they
share a rank using competition ranking, for example `1, 1, 3`. Equal-ranked
options are displayed by asset code ascending for deterministic output; this
display order does not change their rank.

---

## 10. Date Range

The user selects:

- start date
- end date

The end date must be later than the start date.

Input dates use the Gregorian calendar and are interpreted in the
`Asia/Tehran` timezone. Future dates are not accepted. The maximum comparison
range is 10 years.

The initial amount must be a positive whole number of Toman and must not exceed:

```text
1,000,000,000,000,000 Toman
```

The earliest accepted date is configurable and is determined by the
intersection of historical coverage across all active providers.

The MVP should not assume that the comparison must always cover exactly one year.

For example, the architecture should allow:

```text
3 months
6 months
1 year
2 years
```

provided required historical data is available.

---

## 11. Missing Market Dates

The exact requested date may not always have available market data.

The product must not silently fabricate prices.

If another nearby date is used, the result must preserve:

```text
requested date
effective date
```

The exact resolution policy is defined in `CALCULATION-RULES.md`.

If any required BTC, ETH, SOL, XAU, or USD/Toman input remains unavailable after
applying that policy, the entire comparison fails with an error that identifies
the unavailable data series. The MVP does not return partial results or partial
rankings.

---

## 12. Fees and Costs

The MVP ignores:

- exchange fees
- broker fees
- network fees
- taxes
- bid/ask spread
- slippage
- custody fees

Therefore results represent theoretical historical performance.

The UI/API should eventually make this assumption clear to users.

---

## 13. Nature of the Calculation

Investment Hindsight performs historical simulation.

It does NOT provide:

- investment advice
- guaranteed future returns
- price predictions
- buy/sell recommendations

Historical performance must not be presented as a prediction of future performance.

---

## 14. MVP Non-Goals

The MVP does NOT include:

- authentication
- user profiles
- saved portfolios
- saved comparison requests or results
- Iranian stocks
- Iranian gold
- Iranian coins
- silver
- copper
- fixed-income funds
- gold funds
- Top 10 cryptocurrencies
- Top 50 cryptocurrencies
- DCA
- portfolio construction
- portfolio rebalancing
- future-price prediction
- investment recommendations
- inflation adjustment
- frontend or UI implementation

These features may be considered after the core comparison engine is working correctly.

---

## 15. MVP Success Criteria

The MVP is successful when a user can provide:

```text
Amount in Toman
Start Date
End Date
```

and receive a historical comparison between:

```text
Toman
Bitcoin
Ethereum
Solana
Global Gold
```

with understandable Toman-denominated results and rankings.

The current implementation scope is backend and REST API only. Frontend
technology selection, scaffolding, and UI design require a separate decision.

Comparison requests and calculated results are not persisted. Only normalized
historical market data and its source metadata may be cached or persisted. No
user information is stored.
