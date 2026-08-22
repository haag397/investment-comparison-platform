package com.investmenthindsight.infrastructure.provider;

import com.fasterxml.jackson.databind.JsonNode;
import com.investmenthindsight.application.error.HistoricalDataNotFoundException;
import com.investmenthindsight.application.error.ProviderAccessException;
import com.investmenthindsight.application.port.MarketDataProvider;
import com.investmenthindsight.domain.model.MarketDataObservation;
import com.investmenthindsight.domain.model.MarketSeries;
import com.investmenthindsight.infrastructure.config.CoinGeckoProperties;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.util.UriComponentsBuilder;

import java.math.BigDecimal;
import java.net.URI;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Comparator;
import java.util.Map;
import java.util.stream.StreamSupport;

@Component
public class CoinGeckoMarketDataProvider implements MarketDataProvider {

    private static final String PROVIDER = "COINGECKO";
    private static final Map<MarketSeries, String> COIN_IDS = Map.of(
            MarketSeries.BTC_USD, "bitcoin",
            MarketSeries.ETH_USD, "ethereum",
            MarketSeries.SOL_USD, "solana"
    );

    private final ProviderHttpClient httpClient;
    private final CoinGeckoProperties properties;

    public CoinGeckoMarketDataProvider(ProviderHttpClient httpClient, CoinGeckoProperties properties) {
        this.httpClient = httpClient;
        this.properties = properties;
    }

    @Override
    public String providerName() {
        return PROVIDER;
    }

    @Override
    public boolean supports(MarketSeries series) {
        return COIN_IDS.containsKey(series);
    }

    @Override
    public MarketDataObservation fetch(MarketSeries series, LocalDate requestedDate) {
        requireConfiguration();
        String coinId = COIN_IDS.get(series);
        URI uri = UriComponentsBuilder.fromUriString(properties.baseUrl())
                .pathSegment("coins", coinId, "ohlc", "range")
                .queryParam("vs_currency", "usd")
                .queryParam("from", requestedDate.minusDays(series.fallbackDays()).toString())
                .queryParam("to", requestedDate.plusDays(1).toString())
                .queryParam("interval", "daily")
                .build().encode().toUri();

        JsonNode root = httpClient.get(PROVIDER, uri,
                headers -> headers.set("x-cg-pro-api-key", properties.apiKey()));
        if (!root.isArray()) {
            throw ProviderAccessException.badResponse(PROVIDER, "Expected an array of OHLC candles", null);
        }

        Instant retrievedAt = Instant.now();
        return StreamSupport.stream(root.spliterator(), false)
                .map(node -> toPoint(series, requestedDate, node, retrievedAt))
                .filter(point -> !point.effectiveDate().isAfter(requestedDate))
                .filter(point -> !point.effectiveDate().isBefore(requestedDate.minusDays(series.fallbackDays())))
                .max(Comparator.comparing(MarketDataObservation::effectiveDate))
                .orElseThrow(() -> new HistoricalDataNotFoundException(series, requestedDate, series.fallbackDays()));
    }

    private MarketDataObservation toPoint(
            MarketSeries series,
            LocalDate requestedDate,
            JsonNode candle,
            Instant retrievedAt
    ) {
        try {
            if (!candle.isArray() || candle.size() < 5) {
                throw new IllegalArgumentException("OHLC candle must contain five values");
            }
            Instant closeTime = Instant.ofEpochMilli(candle.get(0).longValue());
            LocalDate effectiveDate = closeTime.atZone(ZoneOffset.UTC).toLocalDate().minusDays(1);
            BigDecimal close = new BigDecimal(candle.get(4).asText());
            return new MarketDataObservation(series, close, "USD", requestedDate, effectiveDate, PROVIDER,
                    "DAILY_CLOSE", "UTC", retrievedAt);
        } catch (RuntimeException exception) {
            throw ProviderAccessException.badResponse(PROVIDER, "Invalid OHLC candle in provider response", exception);
        }
    }

    private void requireConfiguration() {
        if (!StringUtils.hasText(properties.apiKey())) {
            throw ProviderAccessException.unavailable(PROVIDER,
                    "COINGECKO_API_KEY is not configured; a paid CoinGecko plan is required");
        }
    }
}
