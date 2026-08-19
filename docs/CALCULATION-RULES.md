# Investment Hindsight — Calculation Rules

## 1. Base Currency

The base currency for the MVP is Toman.

All initial investment amounts are entered in Toman.

All final comparison values are returned in Toman.

---

## 2. Toman Cash

For Toman cash:

```text
finalValue = initialValue
profit = 0
returnPercentage = 0
```

No inflation adjustment is applied.

---

## 3. USD-Priced Assets

The following MVP assets are treated as USD-priced assets:

```text
BTC
ETH
SOL
XAU
```

`XAU` is the global spot gold price in US dollars per troy ounce. It does not
represent gold futures, a gold ETF, or Iranian domestic gold.

The exchange rate is defined as:

```text
USD_TOMAN = number of Toman required to buy one US dollar
```

The free-market USD/Toman rate is used. If a provider supplies Rial, normalize
it before calculation:

```text
Toman = Rial / 10
```

USDT/Toman is not assumed to equal USD/Toman. It may be used only if explicitly
approved and documented as a proxy in `DATA-SOURCES.md`.

To simulate an investment, the system needs:

```text
initial Toman amount

USD/Toman rate at start

asset/USD price at start

asset/USD price at end

USD/Toman rate at end
```

---

## 4. Toman to USD

Calculate available USD at the start date:

```text
initialUsd =
initialToman / startUsdTomanRate
```

---

## 5. Asset Purchase

Calculate theoretical quantity purchased:

```text
assetQuantity =
initialUsd / startAssetUsdPrice
```

Fractional ownership is allowed for MVP calculations.

---

## 6. Final USD Value

Calculate the USD value of the asset at the end date:

```text
finalUsd =
assetQuantity * endAssetUsdPrice
```

---

## 7. Final Toman Value

Convert final USD value back to Toman:

```text
finalToman =
finalUsd * endUsdTomanRate
```

---

## 8. Profit or Loss

```text
profitOrLoss =
finalToman - initialToman
```

A positive value represents profit.

A negative value represents loss.

---

## 9. Return Percentage

```text
returnPercentage =
(profitOrLoss / initialToman) * 100
```

---

## 10. Example Flow

Conceptually:

```text
100,000,000 Toman
        ↓
start USD/Toman rate
        ↓
USD available at start
        ↓
start BTC/USD price
        ↓
BTC quantity
        ↓
end BTC/USD price
        ↓
final USD value
        ↓
end USD/Toman rate
        ↓
final Toman value
```

The same calculation model applies to:

```text
BTC
ETH
SOL
XAU
```

using the appropriate historical asset price.

---

## 11. Precision

Use `BigDecimal` for:

- Toman amounts
- USD amounts
- asset prices
- exchange rates
- asset quantities
- profit/loss
- return percentages

Never use `float` or `double` for financial calculations.

The MVP uses these rules:

- intermediate operations use `MathContext.DECIMAL128`
- division uses scale 18 and `RoundingMode.HALF_UP`
- provider prices and exchange rates retain the precision received from the provider
- calculated asset quantity uses scale 18
- final Toman value for display is rounded to a whole number with `HALF_UP`
- displayed Toman profit or loss is rounded to a whole number with `HALF_UP`
- displayed return percentage uses scale 2 with `HALF_UP`

Ranking always uses the calculated final Toman value before display rounding.
API decimal and financial values are serialized as JSON strings so JavaScript
clients do not lose precision.

---

## 12. Historical Date Resolution

The system must preserve both:

```text
requestedDate
effectiveDate
```

Never fabricate a missing price.

Input dates use the Gregorian calendar and are interpreted in the
`Asia/Tehran` timezone. Provider observations retain their provider timezone
and daily-price meaning.

For the MVP, when an exact historical value is unavailable, use the nearest
previous available value within the configured maximum fallback window:

| Data series | Maximum previous-date fallback |
| --- | ---: |
| BTC/USD, ETH/USD, SOL/USD | 2 calendar days |
| XAU/USD | 7 calendar days |
| USD/Toman | 7 calendar days |

If no value exists inside the relevant window, that input is unavailable.

Conceptually:

```text
requested: 2026-08-16
available: 2026-08-15

effective date:
2026-08-15
```

Each input to the calculation must independently preserve:

- `requestedDate`
- `effectiveDate`
- `provider`
- `priceType`
- `providerTimezone`

At minimum, the response must distinguish `assetStartPriceDate`,
`assetEndPriceDate`, `exchangeRateStartDate`, and `exchangeRateEndDate` as the
effective dates of their respective inputs. A single effective start or end
date is not sufficient. Toman cash has no external market-data dates.

---

## 13. Ranking

After all supported investment options are calculated, rank them by:

```text
finalTomanValue DESC
```

Highest final Toman value receives rank 1.

Exact ties in the unrounded calculated value use competition ranking:

```text
1, 1, 3
```

For stable display, tied options are ordered by asset code ascending. This
ordering does not alter the shared rank.

---

## 14. Fees

For MVP:

```text
fee = 0
tax = 0
spread = 0
slippage = 0
```

Do not subtract transaction costs.

Future versions may introduce cost-aware calculations.

---

## 15. Invalid Input

A comparison request is invalid when:

- initial amount is zero or negative
- initial amount contains a fractional Toman
- initial amount exceeds `1,000,000,000,000,000` Toman
- start date is missing
- end date is missing
- end date is not later than start date
- start date or end date is in the future in `Asia/Tehran`
- the date range exceeds 10 years
- either date is earlier than the configured earliest supported date

The earliest supported date is the intersection of historical coverage across
all active providers and must be supplied through configuration.

Return an appropriate application error.

---

## 16. Missing Required Data

If required historical data cannot be obtained for an investment option, do not fabricate a result.

The system should identify which required value is unavailable.

Examples:

```text
BTC historical price unavailable
XAU historical price unavailable
USD/Toman historical rate unavailable
```

The MVP is all-or-nothing. If any required BTC, ETH, SOL, XAU, or USD/Toman
value is unavailable, the comparison endpoint returns a specific error that
identifies every unavailable series discovered for the request. It must not
return a successful partial comparison or a partial ranking.

---

## 17. Current Assumptions

MVP calculations assume:

- perfect execution at the historical reference price
- unlimited fractional asset ownership
- no transaction costs
- no taxes
- no spread
- no liquidity constraints
- no inflation adjustment

These assumptions should remain explicit and should not be silently changed.
