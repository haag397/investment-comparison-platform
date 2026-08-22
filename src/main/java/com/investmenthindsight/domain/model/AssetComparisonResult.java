package com.investmenthindsight.domain.model;

import java.math.BigDecimal;

public record AssetComparisonResult(
        Asset asset,
        BigDecimal finalValueToman,
        BigDecimal profitLossToman,
        BigDecimal returnPercentage,
        BigDecimal quantity,
        MarketDataObservation startPrice,
        MarketDataObservation endPrice,
        MarketDataObservation startExchangeRate,
        MarketDataObservation endExchangeRate,
        int rank
) {
    public AssetComparisonResult withRank(int newRank) {
        return new AssetComparisonResult(asset, finalValueToman, profitLossToman, returnPercentage, quantity,
                startPrice, endPrice, startExchangeRate, endExchangeRate, newRank);
    }
}
