package com.investmenthindsight.infrastructure.provider;

import com.fasterxml.jackson.databind.JsonNode;
import com.investmenthindsight.application.error.HistoricalDataNotFoundException;
import com.investmenthindsight.application.error.ProviderAccessException;
import com.investmenthindsight.application.port.MarketDataProvider;
import com.investmenthindsight.domain.model.MarketDataObservation;
import com.investmenthindsight.domain.model.MarketSeries;
import com.investmenthindsight.infrastructure.config.NavasanProperties;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.util.UriComponentsBuilder;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URI;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.Comparator;
import java.util.Locale;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

@Component
public class NavasanMarketDataProvider implements MarketDataProvider {

    private static final String PROVIDER = "NAVASAN";
    private static final ZoneId TEHRAN = ZoneId.of("Asia/Tehran");

    private final ProviderHttpClient httpClient;
    private final NavasanProperties properties;

    public NavasanMarketDataProvider(ProviderHttpClient httpClient, NavasanProperties properties) {
        this.httpClient = httpClient;
        this.properties = properties;
    }

    @Override
    public String providerName() {
        return PROVIDER;
    }

    @Override
    public boolean supports(MarketSeries series) {
        return series == MarketSeries.USD_TOMAN;
    }

    @Override
    public MarketDataObservation fetch(MarketSeries series, LocalDate requestedDate) {
        Unit unit = requireConfiguration();
        long from = requestedDate.minusDays(series.fallbackDays()).atStartOfDay(TEHRAN).toEpochSecond();
        long to = requestedDate.plusDays(1).atStartOfDay(TEHRAN).minusNanos(1).toEpochSecond();
        URI uri = UriComponentsBuilder.fromUriString(properties.baseUrl())
                .pathSegment("ohlcSearch")
                .path("/")
                .queryParam("api_key", properties.apiKey())
                .queryParam("item", properties.item())
                .queryParam("start", from)
                .queryParam("end", to)
                .build().encode().toUri();

        JsonNode root = httpClient.get(PROVIDER, uri, headers -> { });
        JsonNode values = locateValues(root);
        if (!values.isArray()) {
            throw ProviderAccessException.badResponse(PROVIDER, "Expected an OHLC array", null);
        }

        Instant retrievedAt = Instant.now();
        return StreamSupport.stream(values.spliterator(), false)
                .map(node -> toPoint(series, requestedDate, node, retrievedAt, unit))
                .filter(point -> !point.effectiveDate().isAfter(requestedDate))
                .filter(point -> !point.effectiveDate().isBefore(requestedDate.minusDays(series.fallbackDays())))
                .max(Comparator.comparing(MarketDataObservation::effectiveDate))
                .orElseThrow(() -> new HistoricalDataNotFoundException(series, requestedDate, series.fallbackDays()));
    }

    private JsonNode locateValues(JsonNode root) {
        if (root.isArray()) {
            return root;
        }
        return Stream.of("data", "values", "result")
                .map(root::path)
                .filter(JsonNode::isArray)
                .findFirst()
                .orElse(root);
    }

    private MarketDataObservation toPoint(
            MarketSeries series,
            LocalDate requestedDate,
            JsonNode value,
            Instant retrievedAt,
            Unit unit
    ) {
        try {
            if (!value.hasNonNull("timestamp") || !value.hasNonNull("close")) {
                throw new IllegalArgumentException("OHLC fields are missing");
            }
            long timestamp = Long.parseLong(value.path("timestamp").asText());
            Instant instant = timestamp > 10_000_000_000L
                    ? Instant.ofEpochMilli(timestamp)
                    : Instant.ofEpochSecond(timestamp);
            LocalDate effectiveDate = instant.atZone(TEHRAN).toLocalDate();
            BigDecimal rawClose = new BigDecimal(value.path("close").asText());
            BigDecimal tomanClose = unit == Unit.RIAL
                    ? rawClose.divide(BigDecimal.TEN, 18, RoundingMode.HALF_UP).stripTrailingZeros()
                    : rawClose;
            return new MarketDataObservation(series, tomanClose, "TOMAN", requestedDate, effectiveDate, PROVIDER,
                    "DAILY_CLOSE", TEHRAN.getId(), retrievedAt);
        } catch (RuntimeException exception) {
            throw ProviderAccessException.badResponse(PROVIDER, "Invalid USD rate in provider response", exception);
        }
    }

    private Unit requireConfiguration() {
        if (!StringUtils.hasText(properties.apiKey())) {
            throw ProviderAccessException.unavailable(PROVIDER, "NAVASAN_API_KEY is not configured");
        }
        if (!StringUtils.hasText(properties.valueUnit())) {
            throw ProviderAccessException.unavailable(PROVIDER,
                    "NAVASAN_VALUE_UNIT must be explicitly set to RIAL or TOMAN after verifying the account feed");
        }
        try {
            return Unit.valueOf(properties.valueUnit().trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            throw ProviderAccessException.unavailable(PROVIDER,
                    "NAVASAN_VALUE_UNIT must be RIAL or TOMAN", exception);
        }
    }

    private enum Unit {
        RIAL,
        TOMAN
    }
}
