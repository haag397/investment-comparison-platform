package com.investmenthindsight.application;

import com.investmenthindsight.application.port.MarketDataGateway;
import com.investmenthindsight.domain.model.Asset;
import com.investmenthindsight.domain.model.AssetComparisonResult;
import com.investmenthindsight.domain.model.ComparisonInput;
import com.investmenthindsight.domain.model.ExchangeRate;
import com.investmenthindsight.domain.model.HistoricalPrice;
import com.investmenthindsight.domain.model.MarketDataObservation;
import com.investmenthindsight.domain.model.MarketSeries;
import com.investmenthindsight.domain.service.InvestmentCalculator;
import com.investmenthindsight.domain.service.PerformanceRankingService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class CompareInvestmentsService {

    private static final List<Asset> MARKET_ASSETS = List.of(Asset.BTC, Asset.ETH, Asset.SOL, Asset.XAU);

    private final MarketDataGateway marketDataGateway;
    private final InvestmentCalculator calculator;
    private final PerformanceRankingService rankingService;

    public CompareInvestmentsService(
            MarketDataGateway marketDataGateway,
            InvestmentCalculator calculator,
            PerformanceRankingService rankingService
    ) {
        this.marketDataGateway = marketDataGateway;
        this.calculator = calculator;
        this.rankingService = rankingService;
    }

    public ComparisonResult compare(ComparisonInput input) {
        ExchangeRate startRate = new ExchangeRate(
                marketDataGateway.resolve(MarketSeries.USD_TOMAN, input.startDate()));
        ExchangeRate endRate = new ExchangeRate(
                marketDataGateway.resolve(MarketSeries.USD_TOMAN, input.endDate()));

        List<AssetComparisonResult> performances = new ArrayList<>();
        performances.add(calculator.calculateToman(input.initialAmountToman()));
        for (Asset asset : MARKET_ASSETS) {
            MarketSeries series = MarketSeries.forAsset(asset);
            HistoricalPrice startPrice = new HistoricalPrice(asset,
                    marketDataGateway.resolve(series, input.startDate()));
            HistoricalPrice endPrice = new HistoricalPrice(asset,
                    marketDataGateway.resolve(series, input.endDate()));
            performances.add(calculator.calculateAsset(asset, input.initialAmountToman(), startPrice,
                    endPrice, startRate, endRate));
        }

        return new ComparisonResult(input, rankingService.rank(performances));
    }
}
