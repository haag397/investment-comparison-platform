package com.investmenthindsight.infrastructure.provider;

import com.fasterxml.jackson.databind.JsonNode;
import com.investmenthindsight.application.error.HistoricalDataNotFoundException;
import com.investmenthindsight.application.error.ProviderAccessException;
import com.investmenthindsight.application.port.MarketDataProvider;
import com.investmenthindsight.domain.model.MarketDataObservation;
import com.investmenthindsight.domain.model.MarketSeries;
import com.investmenthindsight.infrastructure.config.TwelveDataProperties;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.util.UriComponentsBuilder;

import java.math.BigDecimal;
import java.net.URI;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.stream.StreamSupport;

@Component
public class TwelveDataMarketDataProvider implements MarketDataProvider {

    private static final String PROVIDER = "TWELVE_DATA";

    private final ProviderHttpClient httpClient;
    private final TwelveDataProperties properties;

    public TwelveDataMarketDataProvider(ProviderHttpClient httpClient, TwelveDataProperties properties) {
        this.httpClient = httpClient;
        this.properties = properties;
    }

    @Override
    public String providerName() {
        return PROVIDER;
    }

    @Override
    public boolean supports(MarketSeries series) {
        return series == MarketSeries.XAU_USD;
    }

    @Override
    public MarketDataObservation fetch(MarketSeries series, LocalDate requestedDate) {
        requireConfiguration();
        URI uri = UriComponentsBuilder.fromUriString(properties.baseUrl())
                .pathSegment("time_series")
                .queryParam("symbol", "XAU/USD")
                .queryParam("interval", "1day")
                .queryParam("start_date", requestedDate.minusDays(series.fallbackDays()).toString())
                .queryParam("end_date", requestedDate.toString())
                .queryParam("timezone", "UTC")
                .queryParam("order", "ASC")
                .queryParam("apikey", properties.apiKey())
                .build().encode().toUri();

        JsonNode root = httpClient.get(PROVIDER, uri, headers -> { });
        if ("error".equalsIgnoreCase(root.path("status").asText())) {
            throw ProviderAccessException.badResponse(PROVIDER, "Provider returned an error payload", null);
        }
        JsonNode values = root.path("values");
        if (!values.isArray()) {
            throw ProviderAccessException.badResponse(PROVIDER, "Expected a values array", null);
        }

        Instant retrievedAt = Instant.now();
        String providerTimezone = root.path("meta").path("timezone").asText("UTC");
        return StreamSupport.stream(values.spliterator(), false)
                .map(node -> toPoint(series, requestedDate, node, retrievedAt, providerTimezone))
                .filter(point -> !point.effectiveDate().isAfter(requestedDate))
                .filter(point -> !point.effectiveDate().isBefore(requestedDate.minusDays(series.fallbackDays())))
                .max(Comparator.comparing(MarketDataObservation::effectiveDate))
                .orElseThrow(() -> new HistoricalDataNotFoundException(series, requestedDate, series.fallbackDays()));
    }

    private MarketDataObservation toPoint(
            MarketSeries series,
            LocalDate requestedDate,
            JsonNode value,
            Instant retrievedAt,
        String providerTimezone
    ) {
        try {
            if (!value.hasNonNull("datetime") || !value.hasNonNull("close")) {
                throw new IllegalArgumentException("Daily value fields are missing");
            }
            LocalDate effectiveDate = LocalDate.parse(value.path("datetime").asText().substring(0, 10));
            BigDecimal close = new BigDecimal(value.path("close").asText());
            return new MarketDataObservation(series, close, "USD", requestedDate, effectiveDate, PROVIDER,
                    "DAILY_CLOSE", providerTimezone, retrievedAt);
        } catch (RuntimeException exception) {
            throw ProviderAccessException.badResponse(PROVIDER, "Invalid XAU/USD value in provider response", exception);
        }
    }

    private void requireConfiguration() {
        if (!StringUtils.hasText(properties.apiKey())) {
            throw ProviderAccessException.unavailable(PROVIDER,
                    "TWELVE_DATA_API_KEY is not configured; an appropriately licensed plan is required");
        }
    }
}
