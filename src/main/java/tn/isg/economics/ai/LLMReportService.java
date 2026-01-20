package tn.isg.economics.ai;

import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.ollama.OllamaChatModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import tn.isg.economics.model.PricePrediction;
import tn.isg.economics.service.ReportGenerator;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * LangChain4j report generator.
 *
 * Supports:
 * - Ollama (local): USE_OLLAMA=true
 * - OpenAI (cloud): USE_OPENAI=true + OPENAI_API_KEY
 * - Fallback template (no network)
 */
public class LLMReportService implements ReportGenerator {
    private static final Logger log = LoggerFactory.getLogger(LLMReportService.class);

    private final ChatLanguageModel chatModel; // null => fallback

    private LLMReportService(ChatLanguageModel chatModel) {
        this.chatModel = chatModel;
    }

    public static LLMReportService fromEnvironment() {
        boolean useOllama = Boolean.parseBoolean(System.getenv().getOrDefault("USE_OLLAMA", "false"));
        boolean useOpenAi = Boolean.parseBoolean(System.getenv().getOrDefault("USE_OPENAI", "false"));

        try {
            if (useOllama) {
                String baseUrl = System.getenv().getOrDefault("OLLAMA_BASE_URL", "http://localhost:11434");
                String model = System.getenv().getOrDefault("OLLAMA_MODEL", "llama3");
                log.info("LLM: Ollama enabled ({} / {})", baseUrl, model);

                ChatLanguageModel m = OllamaChatModel.builder()
                        .baseUrl(baseUrl)
                        .modelName(model)
                        .build();

                return new LLMReportService(m);
            }

            if (useOpenAi) {
                String apiKey = System.getenv("OPENAI_API_KEY");
                if (apiKey == null || apiKey.isBlank()) {
                    log.warn("USE_OPENAI=true but OPENAI_API_KEY missing -> fallback");
                    return new LLMReportService(null);
                }
                String model = System.getenv().getOrDefault("OPENAI_MODEL", "gpt-4o-mini");
                log.info("LLM: OpenAI enabled (model={})", model);

                ChatLanguageModel m = OpenAiChatModel.builder()
                        .apiKey(apiKey)
                        .modelName(model)
                        .build();

                return new LLMReportService(m);
            }
        } catch (Exception e) {
            log.warn("LLM init failed -> fallback", e);
        }
        return new LLMReportService(null);
    }

    @Override
    public String generateMarketReport(List<PricePrediction> predictions) {
        if (predictions.isEmpty()) return "Aucune prédiction à analyser.";

        String dataSummary = predictions.stream()
                .map(p -> String.format("- %s : %.2f TND/tonne (confiance %.0f%%) [%s]",
                        p.productType().getFrenchName(),
                        p.predictedPrice(),
                        p.confidence() * 100,
                        p.status()))
                .collect(Collectors.joining(" "));

        String prompt = """
                Tu es un analyste économique spécialisé sur la Tunisie.
                Analyse les prévisions suivantes (prix d'export par tonne) et rédige un rapport en français incluant:
                - tendances générales
                - recommandations stratégiques
                - risques
                - opportunités (pays/produits)

                Données:
                %s
                """.formatted(dataSummary);

        if (chatModel == null) return fallbackReport(predictions, dataSummary);
        return chatModel.generate(prompt);
    }

    @Override
    public String generateSummaryReport(List<PricePrediction> predictions) {
        if (predictions.isEmpty()) return "Aucune prédiction.";
        String prompt = "Génère un résumé exécutif (3-4 phrases) des prévisions de prix d'export tunisiennes.";
        if (chatModel == null) return "Résumé: " + predictions.size() + " prévisions générées (mode fallback).";
        return chatModel.generate(prompt);
    }

    private static String fallbackReport(List<PricePrediction> predictions, String dataSummary) {
        double avg = predictions.stream().mapToDouble(PricePrediction::predictedPrice).average().orElse(0);
        var top = predictions.stream()
                .sorted((a, b) -> Double.compare(b.confidence(), a.confidence()))
                .limit(3)
                .toList();

        String tops = top.stream()
                .map(p -> String.format("• %s (%.0f%%)", p.productType().getFrenchName(), p.confidence() * 100))
                .collect(Collectors.joining(" "));
        return """
                === Rapport Intelligence Marché (mode fallback) ===
                Généré: %s

                Données (résumé):
                %s

                Tendance globale:
                - Prix moyen prédit: %.2f TND/tonne
                - Forte confiance principalement sur:
                %s

                Recommandations:
                - Prioriser les produits à plus forte confiance.
                - Diversifier les pays cibles pour réduire le risque.
                - Sur marchés volatils: sécuriser via contrats/hedging si possible.

                Risques:
                - Volatilité et incertitude du marché (VOLATILE/UNPREDICTABLE).
                - Effets saisonniers et logistiques.

                Opportunités:
                - Positionnement premium (qualité, traçabilité) sur marchés UE.
                - Veille marché automatisée hebdomadaire.
                """.formatted(LocalDateTime.now(), dataSummary, avg, tops);
    }
}
