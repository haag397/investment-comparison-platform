package com.investmenthindsight.infrastructure.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("providers.coingecko")
public record CoinGeckoProperties(String baseUrl, String apiKey) {
}
