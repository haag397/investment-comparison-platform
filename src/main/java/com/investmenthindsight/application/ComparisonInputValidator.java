package com.investmenthindsight.application;

import com.investmenthindsight.application.error.ApplicationException;
import com.investmenthindsight.application.error.ErrorCategory;
import com.investmenthindsight.domain.model.ComparisonInput;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;
import java.util.Map;
import java.util.regex.Pattern;

@Component
public class ComparisonInputValidator {

    private static final Pattern WHOLE_NUMBER = Pattern.compile("[0-9]+");
    private static final BigDecimal MAXIMUM_AMOUNT = new BigDecimal("1000000000000000");
    private static final DateTimeFormatter ISO_DATE = DateTimeFormatter.ISO_LOCAL_DATE
            .withResolverStyle(ResolverStyle.STRICT);
    private static final ZoneId TEHRAN = ZoneId.of("Asia/Tehran");

    private final ComparisonPolicyProperties properties;

    public ComparisonInputValidator(ComparisonPolicyProperties properties) {
        this.properties = properties;
    }

    public ComparisonInput validate(String amountText, String startDateText, String endDateText) {
        BigDecimal amount = parseAmount(amountText);
        LocalDate startDate = parseDate("startDate", startDateText);
        LocalDate endDate = parseDate("endDate", endDateText);
        LocalDate today = LocalDate.now(TEHRAN);

        if (startDate.isAfter(today) || endDate.isAfter(today)) {
            throw badRequest("FUTURE_DATE", "Comparison dates cannot be in the future",
                    Map.of("today", today.toString()));
        }
        if (properties.earliestSupportedDate() != null
                && startDate.isBefore(properties.earliestSupportedDate())) {
            throw badRequest("DATE_BEFORE_SUPPORTED_RANGE",
                    "Start date is earlier than the configured supported range",
                    Map.of("earliestSupportedDate", properties.earliestSupportedDate().toString()));
        }
        if (!endDate.isAfter(startDate)) {
            throw badRequest("INVALID_DATE_RANGE", "endDate must be after startDate", Map.of());
        }
        if (endDate.isAfter(startDate.plusYears(10))) {
            throw badRequest("INVALID_DATE_RANGE", "Date range cannot exceed 10 years",
                    Map.of("maximumYears", 10));
        }
        return new ComparisonInput(amount, startDate, endDate);
    }

    private BigDecimal parseAmount(String text) {
        if (text == null || !WHOLE_NUMBER.matcher(text).matches()) {
            throw badRequest("INVALID_AMOUNT", "amount must be a positive whole Toman string", Map.of());
        }
        BigDecimal amount = new BigDecimal(text);
        if (amount.signum() <= 0) {
            throw badRequest("INVALID_AMOUNT", "amount must be positive", Map.of());
        }
        if (amount.compareTo(MAXIMUM_AMOUNT) > 0) {
            throw badRequest("INVALID_AMOUNT", "amount exceeds the maximum allowed value",
                    Map.of("maximum", MAXIMUM_AMOUNT.toPlainString()));
        }
        return amount;
    }

    private LocalDate parseDate(String field, String text) {
        try {
            return LocalDate.parse(text, ISO_DATE);
        } catch (DateTimeException | NullPointerException exception) {
            throw badRequest("INVALID_DATE_FORMAT", field + " must use YYYY-MM-DD",
                    Map.of("field", field));
        }
    }

    private ApplicationException badRequest(String code, String message, Map<String, Object> details) {
        return new ApplicationException(code, message, ErrorCategory.BAD_REQUEST, details);
    }
}
