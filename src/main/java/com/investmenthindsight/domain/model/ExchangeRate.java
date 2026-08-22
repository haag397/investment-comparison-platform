package com.investmenthindsight.domain.model;

import java.math.BigDecimal;

public record ExchangeRate(MarketDataObservation observation) {

    public ExchangeRate {
        if (observation.series() != MarketSeries.USD_TOMAN) {
            throw new IllegalArgumentException("Observation is not a USD/Toman exchange rate");
        }
    }

    public BigDecimal tomanPerUsd() {
        return observation.value();
    }
}
