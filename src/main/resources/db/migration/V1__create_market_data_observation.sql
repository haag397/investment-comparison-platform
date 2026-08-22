CREATE TABLE market_data_observation (
    id BIGSERIAL PRIMARY KEY,
    series VARCHAR(32) NOT NULL,
    numeric_value NUMERIC NOT NULL CHECK (numeric_value > 0),
    quote_currency VARCHAR(16) NOT NULL,
    requested_date DATE NOT NULL,
    effective_date DATE NOT NULL,
    provider VARCHAR(64) NOT NULL,
    price_type VARCHAR(32) NOT NULL,
    provider_timezone VARCHAR(64) NOT NULL,
    retrieved_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT market_data_effective_not_after_requested
        CHECK (effective_date <= requested_date),
    CONSTRAINT market_data_observation_unique_request
        UNIQUE (series, provider, requested_date)
);

CREATE INDEX market_data_observation_effective_lookup_idx
    ON market_data_observation (series, provider, effective_date DESC);
