package com.investmenthindsight.domain.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ComparisonInput(BigDecimal initialAmountToman, LocalDate startDate, LocalDate endDate) {
}
