package tn.isg.economics;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import tn.isg.economics.ai.DjlHeuristicPredictionService;
import tn.isg.economics.ai.LLMReportService;
import tn.isg.economics.dashboard.controller.DashboardController;
import tn.isg.economics.dashboard.service.DefaultStatisticsService;
import tn.isg.economics.dashboard.view.ConsoleDashboardView;
import tn.isg.economics.exception.ModelException;
import tn.isg.economics.repository.CsvExportDataRepository;
import tn.isg.economics.service.EconomicIntelligenceService;

/**
 * Entry point (console). 100% Java Core + Maven.
 */
public class Main {
    private static final Logger log = LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) {
        try {
            var repo = new CsvExportDataRepository("/exports.csv");

            // AI model (DJL integration)
            var predictionModel = new DjlHeuristicPredictionService();
            predictionModel.loadModel();

            // LLM report service (LangChain4j integration)
            var reportService = LLMReportService.fromEnvironment();

            var intelligence = new EconomicIntelligenceService(predictionModel, reportService);

            var statsService = new DefaultStatisticsService();
            var view = new ConsoleDashboardView();
            var controller = new DashboardController(repo, intelligence, statsService, view);

            controller.run();
            predictionModel.unloadModel();
        } catch (ModelException e) {
            log.error("Model error: {}", e.getMessage(), e);
        } catch (Exception e) {
            log.error("Unexpected error: {}", e.getMessage(), e);
        }
    }
}
