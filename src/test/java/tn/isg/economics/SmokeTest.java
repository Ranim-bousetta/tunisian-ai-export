package tn.isg.economics;

import org.junit.jupiter.api.Test;
import tn.isg.economics.ai.DjlHeuristicPredictionService;
import tn.isg.economics.ai.LLMReportService;
import tn.isg.economics.model.ExportData;
import tn.isg.economics.model.MarketIndicator;
import tn.isg.economics.model.ProductType;
import tn.isg.economics.service.EconomicIntelligenceService;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Minimal smoke test. */
public class SmokeTest {

    @Test
    void predictionsAreGenerated() throws Exception {
        var model = new DjlHeuristicPredictionService();
        model.loadModel();

        var llm = LLMReportService.fromEnvironment();
        var service = new EconomicIntelligenceService(model, llm);

        List<ExportData> exports = List.of(
                new ExportData(LocalDate.now(), ProductType.OLIVE_OIL, 3500, 100, "France", MarketIndicator.RISING),
                new ExportData(LocalDate.now(), ProductType.DATES, 2500, 80, "Germany", MarketIndicator.STABLE)
        );

        var preds = service.analyzeExports(exports);
        assertEquals(2, preds.size());
        assertTrue(preds.get(0).predictedPrice() > 0);

        model.unloadModel();
    }
}
