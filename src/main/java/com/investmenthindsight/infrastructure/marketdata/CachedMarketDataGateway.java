package com.investmenthindsight.infrastructure.marketdata;

import com.investmenthindsight.application.error.ProviderAccessException;
import com.investmenthindsight.application.port.MarketDataProvider;
import com.investmenthindsight.application.port.MarketDataGateway;
import com.investmenthindsight.application.port.MarketDataRepository;
import com.investmenthindsight.domain.model.MarketDataObservation;
import com.investmenthindsight.domain.model.MarketSeries;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Component
public class CachedMarketDataGateway implements MarketDataGateway {

    private final List<MarketDataProvider> providers;
    private final MarketDataRepository repository;

    public CachedMarketDataGateway(
            List<MarketDataProvider> providers,
            MarketDataRepository repository
    ) {
        this.providers = List.copyOf(providers);
        this.repository = repository;
    }

    @Override
    public MarketDataObservation resolve(MarketSeries series, LocalDate requestedDate) {
        List<MarketDataProvider> matchingProviders = providers.stream()
                .filter(candidate -> candidate.supports(series))
                .toList();
        if (matchingProviders.size() != 1) {
            throw ProviderAccessException.unavailable("CONFIGURATION",
                    "Exactly one market-data provider must support " + series);
        }
        MarketDataProvider provider = matchingProviders.getFirst();

        return repository.find(series, provider.providerName(), requestedDate)
                .orElseGet(() -> repository.save(provider.fetch(series, requestedDate)));
    }
}
