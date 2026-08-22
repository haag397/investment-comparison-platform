package com.investmenthindsight.infrastructure.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@ConfigurationProperties("provider-http")
public record ProviderHttpProperties(Duration connectTimeout, Duration readTimeout, int maxAttempts) {
}
