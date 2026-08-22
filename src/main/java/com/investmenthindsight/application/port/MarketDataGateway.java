package com.investmenthindsight.application.port;

import com.investmenthindsight.domain.model.MarketDataObservation;
import com.investmenthindsight.domain.model.MarketSeries;

import java.time.LocalDate;

public interface MarketDataGateway {
    MarketDataObservation resolve(MarketSeries series, LocalDate requestedDate);
}
