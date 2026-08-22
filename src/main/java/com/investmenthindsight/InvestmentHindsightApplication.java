package com.investmenthindsight;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class InvestmentHindsightApplication {

    public static void main(String[] args) {
        SpringApplication.run(InvestmentHindsightApplication.class, args);
    }
}
