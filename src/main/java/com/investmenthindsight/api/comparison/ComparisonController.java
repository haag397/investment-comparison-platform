package com.investmenthindsight.api.comparison;

import com.investmenthindsight.application.CompareInvestmentsService;
import com.investmenthindsight.application.ComparisonInputValidator;
import com.investmenthindsight.application.error.ApplicationException;
import com.investmenthindsight.application.error.ErrorCategory;
import com.investmenthindsight.domain.model.ComparisonInput;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/comparisons")
@Tag(name = "Comparisons")
public class ComparisonController {

    private final ComparisonInputValidator validator;
    private final CompareInvestmentsService service;
    private final ComparisonResponseMapper responseMapper;

    public ComparisonController(
            ComparisonInputValidator validator,
            CompareInvestmentsService service,
            ComparisonResponseMapper responseMapper
    ) {
        this.validator = validator;
        this.service = service;
        this.responseMapper = responseMapper;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "Compare historical performance of all MVP assets")
    public ComparisonResponse compare(@RequestBody ComparisonRequest request) {
        if (request == null) {
            throw new ApplicationException("INVALID_REQUEST", "Request body is required",
                    ErrorCategory.BAD_REQUEST, Map.of());
        }
        ComparisonInput input = validator.validate(request.amount(), request.startDate(), request.endDate());
        return responseMapper.map(service.compare(input));
    }
}
