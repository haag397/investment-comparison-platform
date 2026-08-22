package com.investmenthindsight.application.error;

import com.investmenthindsight.domain.model.MarketSeries;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public class HistoricalDataNotFoundException extends ApplicationException {

    public HistoricalDataNotFoundException(MarketSeries series, LocalDate requestedDate, int fallbackDays) {
        super("HISTORICAL_DATA_NOT_FOUND",
                "Required historical market data is unavailable within the allowed fallback window",
                ErrorCategory.NOT_FOUND,
                Map.of("unavailableSeries", List.of(displayName(series)), "requestedDate", requestedDate.toString(),
                        "fallbackDays", fallbackDays));
    }

    private static String displayName(MarketSeries series) {
        return series.name().replace('_', '/');
    }
}
