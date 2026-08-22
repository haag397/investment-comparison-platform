package com.investmenthindsight.application;

import com.investmenthindsight.domain.model.AssetComparisonResult;
import com.investmenthindsight.domain.model.ComparisonInput;

import java.util.List;

public record ComparisonResult(ComparisonInput input, List<AssetComparisonResult> results) {
}
