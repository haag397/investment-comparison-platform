package com.investmenthindsight.infrastructure.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("providers.twelve-data")
public record TwelveDataProperties(String baseUrl, String apiKey) {
}
