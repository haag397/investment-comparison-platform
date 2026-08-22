package com.investmenthindsight.infrastructure.config;

import com.investmenthindsight.domain.service.InvestmentCalculator;
import com.investmenthindsight.domain.service.PerformanceRankingService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DomainConfiguration {

    @Bean
    InvestmentCalculator investmentCalculator() {
        return new InvestmentCalculator();
    }

    @Bean
    PerformanceRankingService performanceRankingService() {
        return new PerformanceRankingService();
    }
}
