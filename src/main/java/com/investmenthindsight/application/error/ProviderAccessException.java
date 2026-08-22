package com.investmenthindsight.application.error;

import java.util.Map;

public class ProviderAccessException extends ApplicationException {

    private ProviderAccessException(
            String code,
            String message,
            ErrorCategory category,
            String provider,
            Throwable cause
    ) {
        super(code, message, category, Map.of("provider", provider), cause);
    }

    public static ProviderAccessException unavailable(String provider, String message) {
        return new ProviderAccessException("MARKET_DATA_SERVICE_UNAVAILABLE", message,
                ErrorCategory.SERVICE_UNAVAILABLE, provider, null);
    }

    public static ProviderAccessException unavailable(String provider, String message, Throwable cause) {
        return new ProviderAccessException("MARKET_DATA_SERVICE_UNAVAILABLE", message,
                ErrorCategory.SERVICE_UNAVAILABLE, provider, cause);
    }

    public static ProviderAccessException badResponse(String provider, String message, Throwable cause) {
        return new ProviderAccessException("MARKET_DATA_PROVIDER_ERROR", message,
                ErrorCategory.BAD_GATEWAY, provider, cause);
    }
}
