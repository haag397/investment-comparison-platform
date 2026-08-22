package com.investmenthindsight.infrastructure.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("providers.navasan")
public record NavasanProperties(String baseUrl, String apiKey, String item, String valueUnit) {
}
