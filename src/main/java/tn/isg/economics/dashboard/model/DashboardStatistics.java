package tn.isg.economics.dashboard.model;

import lombok.Builder;

import java.util.Map;

/** Dashboard statistics record (with Lombok builder). */
@Builder
public record DashboardStatistics(
        double averagePrice,
        double minPrice,
        double maxPrice,
        double standardDeviation,
        Map<String, Double> productRevenue,
        Map<String, Integer> countryDistribution,
        int totalPredictions,
        double averageConfidence
) { }
