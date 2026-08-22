package com.investmenthindsight.api.comparison;

import java.util.List;

public record ComparisonResponse(
        String amount,
        String startDate,
        String endDate,
        List<AssetResultResponse> results
) {
    public record AssetResultResponse(
            String asset,
            String initialValueToman,
            String finalValueToman,
            String profitOrLossToman,
            String returnPercentage,
            int rank,
            CalculationDetailsResponse calculationDetails
    ) {
    }

    public record CalculationDetailsResponse(
            String assetQuantity,
            String startAssetPriceUsd,
            String endAssetPriceUsd,
            String startUsdTomanRate,
            String endUsdTomanRate,
            String assetStartPriceDate,
            String assetEndPriceDate,
            String exchangeRateStartDate,
            String exchangeRateEndDate,
            MarketDataResponse marketData
    ) {
    }

    public record MarketDataResponse(
            ProvenanceResponse assetStart,
            ProvenanceResponse assetEnd,
            ProvenanceResponse exchangeRateStart,
            ProvenanceResponse exchangeRateEnd
    ) {
    }

    public record ProvenanceResponse(
            String requestedDate,
            String effectiveDate,
            String provider,
            String priceType,
            String providerTimezone
    ) {
    }
}
