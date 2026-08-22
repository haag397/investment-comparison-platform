package com.investmenthindsight.application.port;

import com.investmenthindsight.domain.model.MarketDataObservation;
import com.investmenthindsight.domain.model.MarketSeries;

import java.time.LocalDate;

public interface MarketDataProvider {
    String providerName();

    boolean supports(MarketSeries series);

    MarketDataObservation fetch(MarketSeries series, LocalDate requestedDate);
}
