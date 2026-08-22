package com.investmenthindsight.domain.service;

import com.investmenthindsight.domain.model.Asset;
import com.investmenthindsight.domain.model.AssetComparisonResult;
import com.investmenthindsight.domain.model.ExchangeRate;
import com.investmenthindsight.domain.model.HistoricalPrice;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;

public class InvestmentCalculator {

    private static final MathContext MC = MathContext.DECIMAL128;
    private static final int DIVISION_SCALE = 18;

    public AssetComparisonResult calculateToman(BigDecimal initialAmount) {
        return new AssetComparisonResult(Asset.TOMAN, initialAmount, BigDecimal.ZERO, BigDecimal.ZERO,
                initialAmount, null, null, null, null, 0);
    }

    public AssetComparisonResult calculateAsset(
            Asset asset,
            BigDecimal initialAmount,
            HistoricalPrice startPrice,
            HistoricalPrice endPrice,
            ExchangeRate startRate,
            ExchangeRate endRate
    ) {
        BigDecimal initialUsd = divide(initialAmount, startRate.tomanPerUsd());
        BigDecimal quantity = divide(initialUsd, startPrice.usdPerUnit());
        BigDecimal finalUsd = quantity.multiply(endPrice.usdPerUnit(), MC);
        BigDecimal finalToman = finalUsd.multiply(endRate.tomanPerUsd(), MC);
        BigDecimal profitLoss = finalToman.subtract(initialAmount, MC);
        BigDecimal returnPercentage = divide(profitLoss, initialAmount)
                .multiply(BigDecimal.valueOf(100), MC);

        return new AssetComparisonResult(asset, finalToman, profitLoss, returnPercentage, quantity,
                startPrice.observation(), endPrice.observation(), startRate.observation(), endRate.observation(), 0);
    }

    private BigDecimal divide(BigDecimal dividend, BigDecimal divisor) {
        return dividend.divide(divisor, DIVISION_SCALE, RoundingMode.HALF_UP);
    }
}
