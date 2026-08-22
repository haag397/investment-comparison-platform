package com.investmenthindsight.domain.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

public record MarketDataObservation(
        MarketSeries series,
        BigDecimal value,
        String quoteCurrency,
        LocalDate requestedDate,
        LocalDate effectiveDate,
        String provider,
        String priceType,
        String providerTimezone,
        Instant retrievedAt
) {
    public MarketDataObservation {
        if (series == null || requestedDate == null || effectiveDate == null || retrievedAt == null) {
            throw new IllegalArgumentException("Market data identity and dates are required");
        }
        if (value == null || value.signum() <= 0) {
            throw new IllegalArgumentException("Market data value must be positive");
        }
        if (isBlank(quoteCurrency) || isBlank(provider) || isBlank(priceType) || isBlank(providerTimezone)) {
            throw new IllegalArgumentException("Market data metadata is required");
        }
        if (effectiveDate.isAfter(requestedDate)) {
            throw new IllegalArgumentException("Effective date cannot be after requested date");
        }
    }

    public DataProvenance provenance() {
        return new DataProvenance(requestedDate, effectiveDate, provider, priceType, providerTimezone);
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
