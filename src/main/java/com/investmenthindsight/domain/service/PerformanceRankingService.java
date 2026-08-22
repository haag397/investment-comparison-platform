package com.investmenthindsight.domain.service;

import com.investmenthindsight.domain.model.AssetComparisonResult;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class PerformanceRankingService {

    public List<AssetComparisonResult> rank(List<AssetComparisonResult> performances) {
        List<AssetComparisonResult> sorted = new ArrayList<>(performances);
        sorted.sort(Comparator.comparing(AssetComparisonResult::finalValueToman).reversed()
                .thenComparing(performance -> performance.asset().name()));

        List<AssetComparisonResult> ranked = new ArrayList<>(sorted.size());
        int currentRank = 0;
        for (int index = 0; index < sorted.size(); index++) {
            if (index == 0 || sorted.get(index).finalValueToman()
                    .compareTo(sorted.get(index - 1).finalValueToman()) != 0) {
                currentRank = index + 1;
            }
            ranked.add(sorted.get(index).withRank(currentRank));
        }
        return List.copyOf(ranked);
    }
}
