package com.investmenthindsight.domain.model;

public enum MarketSeries {
    BTC_USD(2),
    ETH_USD(2),
    SOL_USD(2),
    XAU_USD(7),
    USD_TOMAN(7);

    private final int fallbackDays;

    MarketSeries(int fallbackDays) {
        this.fallbackDays = fallbackDays;
    }

    public int fallbackDays() {
        return fallbackDays;
    }

    public static MarketSeries forAsset(Asset asset) {
        return switch (asset) {
            case BTC -> BTC_USD;
            case ETH -> ETH_USD;
            case SOL -> SOL_USD;
            case XAU -> XAU_USD;
            case TOMAN -> throw new IllegalArgumentException("TOMAN has no USD price series");
        };
    }
}
