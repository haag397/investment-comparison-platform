package com.investmenthindsight.application;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.LocalDate;

@ConfigurationProperties("market-data")
public record ComparisonPolicyProperties(LocalDate earliestSupportedDate) {
}
