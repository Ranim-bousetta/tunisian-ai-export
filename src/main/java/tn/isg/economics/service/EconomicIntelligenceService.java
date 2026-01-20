package tn.isg.economics.service;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import tn.isg.economics.model.ExportData;
import tn.isg.economics.model.PricePrediction;

import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/** Orchestrates prediction + report generation. */
@RequiredArgsConstructor
@Getter
public class EconomicIntelligenceService {
    private static final Logger log = LoggerFactory.getLogger(EconomicIntelligenceService.class);

    private final PredictionService predictionModel;
    private final ReportGenerator reportGenerator;

    public List<PricePrediction> analyzeExports(List<ExportData> exports) {
        log.info("Analyzing {} export records", exports.size());

        Predicate<ExportData> isValid = e -> e.pricePerTon() > 0 && e.volume() > 0;

        List<ExportData> valid = exports.stream()
                .filter(isValid)
                .collect(Collectors.toList());

        List<PricePrediction> predictions = predictionModel.predictBatch(valid);

        return predictions.stream()
                .filter(p -> p.confidence() >= 0.50)
                .collect(Collectors.toList());
    }

    public String generateIntelligenceReport(List<PricePrediction> predictions) {
        log.info("Generating report for {} predictions", predictions.size());
        return reportGenerator.generateMarketReport(predictions);
    }
}
