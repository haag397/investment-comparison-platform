package com.investmenthindsight.infrastructure.persistence;

import com.investmenthindsight.application.port.MarketDataRepository;
import com.investmenthindsight.domain.model.MarketDataObservation;
import com.investmenthindsight.domain.model.MarketSeries;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Optional;

@Repository
public class JdbcMarketDataRepository implements MarketDataRepository {

    private static final String SELECT_SQL = """
            SELECT series, numeric_value, quote_currency, requested_date, effective_date,
                   provider, price_type, provider_timezone, retrieved_at
            FROM market_data_observation
            WHERE series = ? AND provider = ? AND requested_date = ?
            """;

    private static final String UPSERT_SQL = """
            INSERT INTO market_data_observation
                (series, numeric_value, quote_currency, requested_date, effective_date,
                 provider, price_type, provider_timezone, retrieved_at)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
            ON CONFLICT (series, provider, requested_date)
            DO UPDATE SET numeric_value = EXCLUDED.numeric_value,
                          quote_currency = EXCLUDED.quote_currency,
                          effective_date = EXCLUDED.effective_date,
                          price_type = EXCLUDED.price_type,
                          provider_timezone = EXCLUDED.provider_timezone,
                          retrieved_at = EXCLUDED.retrieved_at
            """;

    private final JdbcTemplate jdbcTemplate;

    public JdbcMarketDataRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Optional<MarketDataObservation> find(MarketSeries series, String provider, LocalDate requestedDate) {
        return jdbcTemplate.query(SELECT_SQL, this::mapRow, series.name(), provider, requestedDate)
                .stream().findFirst();
    }

    @Override
    public MarketDataObservation save(MarketDataObservation point) {
        jdbcTemplate.update(UPSERT_SQL,
                point.series().name(), point.value(), point.quoteCurrency(), point.requestedDate(),
                point.effectiveDate(), point.provider(), point.priceType(), point.providerTimezone(),
                point.retrievedAt());
        return point;
    }

    private MarketDataObservation mapRow(ResultSet resultSet, int rowNumber) throws SQLException {
        return new MarketDataObservation(
                MarketSeries.valueOf(resultSet.getString("series")),
                resultSet.getBigDecimal("numeric_value"),
                resultSet.getString("quote_currency"),
                resultSet.getObject("requested_date", LocalDate.class),
                resultSet.getObject("effective_date", LocalDate.class),
                resultSet.getString("provider"),
                resultSet.getString("price_type"),
                resultSet.getString("provider_timezone"),
                resultSet.getTimestamp("retrieved_at").toInstant()
        );
    }
}
