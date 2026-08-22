package com.investmenthindsight.api.comparison;

import com.investmenthindsight.application.ComparisonResult;
import com.investmenthindsight.domain.model.AssetComparisonResult;
import com.investmenthindsight.domain.model.MarketDataObservation;
import org.springframework.stereotype.Component;

import java.math.RoundingMode;

import static com.investmenthindsight.api.comparison.ComparisonResponse.AssetResultResponse;
import static com.investmenthindsight.api.comparison.ComparisonResponse.CalculationDetailsResponse;
import static com.investmenthindsight.api.comparison.ComparisonResponse.MarketDataResponse;
import static com.investmenthindsight.api.comparison.ComparisonResponse.ProvenanceResponse;

@Component
public class ComparisonResponseMapper {

    public ComparisonResponse map(ComparisonResult result) {
        return new ComparisonResponse(
                result.input().initialAmountToman().toPlainString(),
                result.input().startDate().toString(),
                result.input().endDate().toString(),
                result.results().stream()
                        .map(performance -> mapPerformance(performance, result.input().initialAmountToman().toPlainString()))
                        .toList()
        );
    }

    private AssetResultResponse mapPerformance(AssetComparisonResult performance, String initialAmount) {
        return new AssetResultResponse(
                performance.asset().name(),
                initialAmount,
                performance.finalValueToman().setScale(0, RoundingMode.HALF_UP).toPlainString(),
                performance.profitLossToman().setScale(0, RoundingMode.HALF_UP).toPlainString(),
                performance.returnPercentage().setScale(2, RoundingMode.HALF_UP).toPlainString(),
                performance.rank(),
                mapDetails(performance)
        );
    }

    private CalculationDetailsResponse mapDetails(AssetComparisonResult performance) {
        if (performance.startPrice() == null) {
            return null;
        }
        return new CalculationDetailsResponse(
                performance.quantity().setScale(18, RoundingMode.HALF_UP).toPlainString(),
                performance.startPrice().value().toPlainString(),
                performance.endPrice().value().toPlainString(),
                performance.startExchangeRate().value().toPlainString(),
                performance.endExchangeRate().value().toPlainString(),
                performance.startPrice().effectiveDate().toString(),
                performance.endPrice().effectiveDate().toString(),
                performance.startExchangeRate().effectiveDate().toString(),
                performance.endExchangeRate().effectiveDate().toString(),
                new MarketDataResponse(
                        mapProvenance(performance.startPrice()),
                        mapProvenance(performance.endPrice()),
                        mapProvenance(performance.startExchangeRate()),
                        mapProvenance(performance.endExchangeRate())
                )
        );
    }

    private ProvenanceResponse mapProvenance(MarketDataObservation point) {
        return new ProvenanceResponse(
                point.requestedDate().toString(),
                point.effectiveDate().toString(),
                point.provider(),
                point.priceType(),
                point.providerTimezone()
        );
    }
}
