package com.investmenthindsight.application.error;

import java.util.Map;

public class ApplicationException extends RuntimeException {

    private final String code;
    private final ErrorCategory category;
    private final Map<String, Object> details;

    public ApplicationException(
            String code,
            String message,
            ErrorCategory category,
            Map<String, Object> details
    ) {
        super(message);
        this.code = code;
        this.category = category;
        this.details = details == null ? Map.of() : Map.copyOf(details);
    }

    public ApplicationException(
            String code,
            String message,
            ErrorCategory category,
            Map<String, Object> details,
            Throwable cause
    ) {
        super(message, cause);
        this.code = code;
        this.category = category;
        this.details = details == null ? Map.of() : Map.copyOf(details);
    }

    public String code() {
        return code;
    }

    public ErrorCategory category() {
        return category;
    }

    public Map<String, Object> details() {
        return details;
    }
}
