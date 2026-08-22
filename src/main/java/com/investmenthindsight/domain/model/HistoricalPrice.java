package com.investmenthindsight.domain.model;

import java.math.BigDecimal;

public record HistoricalPrice(Asset asset, MarketDataObservation observation) {

    public HistoricalPrice {
        if (asset == Asset.TOMAN || MarketSeries.forAsset(asset) != observation.series()) {
            throw new IllegalArgumentException("Observation does not match the asset price series");
        }
    }

    public BigDecimal usdPerUnit() {
        return observation.value();
    }
}
