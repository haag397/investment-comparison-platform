package com.investmenthindsight.domain.model;

import java.time.LocalDate;

public record DataProvenance(
        LocalDate requestedDate,
        LocalDate effectiveDate,
        String provider,
        String priceType,
        String providerTimezone
) {
}
