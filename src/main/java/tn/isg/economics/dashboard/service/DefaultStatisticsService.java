package tn.isg.economics.dashboard.service;

import tn.isg.economics.dashboard.model.DashboardStatistics;
import tn.isg.economics.model.PricePrediction;

import java.util.DoubleSummaryStatistics;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/** Default stats implementation using Streams and Collections. */
public class DefaultStatisticsService implements StatisticsService {

    @Override
    public DashboardStatistics calculateStatistics(java.util.List<PricePrediction> predictions) {
        return calculateFilteredStatistics(predictions, p -> true);
    }

    @Override
    public DashboardStatistics calculateFilteredStatistics(java.util.List<PricePrediction> predictions,
                                                          Predicate<PricePrediction> filter) {
        var filtered = predictions.stream().filter(filter).toList();
        if (filtered.isEmpty()) {
            return DashboardStatistics.builder()
                    .averagePrice(0).minPrice(0).maxPrice(0).standardDeviation(0)
                    .productRevenue(Map.of()).countryDistribution(Map.of())
                    .totalPredictions(0).averageConfidence(0)
                    .build();
        }

        DoubleSummaryStatistics s = filtered.stream()
                .mapToDouble(PricePrediction::predictedPrice)
                .summaryStatistics();

        double avg = s.getAverage();
        double variance = filtered.stream()
                .mapToDouble(p -> Math.pow(p.predictedPrice() - avg, 2))
                .average().orElse(0);

        double std = Math.sqrt(variance);

        Map<String, Double> byProduct = filtered.stream()
                .collect(Collectors.groupingBy(p -> p.productType().getFrenchName(),
                        LinkedHashMap::new,
                        Collectors.summingDouble(PricePrediction::predictedPrice)));

        // Placeholder distribution (can be replaced with destination distribution if you store country in prediction)
        Map<String, Integer> byType = filtered.stream()
                .collect(Collectors.groupingBy(p -> p.productType().name(),
                        LinkedHashMap::new,
                        Collectors.reducing(0, e -> 1, Integer::sum)));

        double avgConf = filtered.stream().mapToDouble(PricePrediction::confidence).average().orElse(0);

        return DashboardStatistics.builder()
                .averagePrice(avg)
                .minPrice(s.getMin())
                .maxPrice(s.getMax())
                .standardDeviation(std)
                .productRevenue(byProduct)
                .countryDistribution(byType)
                .totalPredictions(filtered.size())
                .averageConfidence(avgConf)
                .build();
    }

    @Override
    public Map<String, Double> getTimeSeriesData(java.util.List<PricePrediction> predictions, String groupingKey) {
        if ("month".equalsIgnoreCase(groupingKey)) {
            return predictions.stream()
                    .collect(Collectors.groupingBy(
                            p -> p.predictionDate().getYear() + "-" + String.format("%02d", p.predictionDate().getMonthValue()),
                            TreeMap::new,
                            Collectors.averagingDouble(PricePrediction::predictedPrice)
                    ))
                    .entrySet().stream().collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, (a, b) -> a, LinkedHashMap::new));
        }

        return predictions.stream()
                .collect(Collectors.groupingBy(p -> p.productType().getFrenchName(),
                        LinkedHashMap::new,
                        Collectors.averagingDouble(PricePrediction::predictedPrice)));
    }
}
