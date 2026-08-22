package com.investmenthindsight.application.port;

import com.investmenthindsight.domain.model.MarketDataObservation;
import com.investmenthindsight.domain.model.MarketSeries;

import java.time.LocalDate;
import java.util.Optional;

public interface MarketDataRepository {
    Optional<MarketDataObservation> find(MarketSeries series, String provider, LocalDate requestedDate);

    MarketDataObservation save(MarketDataObservation point);
}
