package tn.isg.economics.dashboard.service;

import tn.isg.economics.dashboard.model.DashboardStatistics;
import tn.isg.economics.model.PricePrediction;

import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

/** Statistics service contract. */
public interface StatisticsService {
    DashboardStatistics calculateStatistics(List<PricePrediction> predictions);
    DashboardStatistics calculateFilteredStatistics(List<PricePrediction> predictions, Predicate<PricePrediction> filter);
    Map<String, Double> getTimeSeriesData(List<PricePrediction> predictions, String groupingKey);
}
