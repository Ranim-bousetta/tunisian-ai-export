package tn.isg.economics.ai;

import ai.djl.ndarray.NDArray;
import ai.djl.ndarray.NDManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import tn.isg.economics.annotation.AIService;
import tn.isg.economics.annotation.ModelValidation;
import tn.isg.economics.exception.ModelException;
import tn.isg.economics.model.ExportData;
import tn.isg.economics.model.PricePrediction;
import tn.isg.economics.model.PredictionStatus;

import java.time.LocalDate;
import java.util.List;

/**
 * DJL-based service (uses DJL NDArrays + a simple heuristic predictor).
 * Replace the heuristic later with a real model without changing the contract.
 */
@AIService(provider = "DJL", version = "0.30.0")
public class DjlHeuristicPredictionService extends BaseAIModel {
    private static final Logger log = LoggerFactory.getLogger(DjlHeuristicPredictionService.class);

    private NDManager manager;

    public DjlHeuristicPredictionService() {
        super("DJL-Heuristic-Price-Predictor");
    }

    @Override
    public void loadModel() throws ModelException {
        try {
            manager = NDManager.newBaseManager();
            isLoaded = true;
            log.info("DJL NDManager initialized");
        } catch (Exception e) {
            throw new ModelException("Failed to initialize DJL", e);
        }
    }

    @Override
    public void unloadModel() {
        if (manager != null) manager.close();
        isLoaded = false;
    }

    @Override
    @ModelValidation(minConfidence = 0.50, description = "Requires at least 50% confidence")
    public PricePrediction predictPrice(ExportData input) {
        validateInput(input);

        try {
            NDArray features = manager.create(new float[]{
                    (float) input.pricePerTon(),
                    (float) input.volume()
            });

            NDArray mean = manager.create(new float[]{2500f, 100f});
            NDArray std = manager.create(new float[]{1000f, 60f}).maximum(1e-6f);
            NDArray z = features.sub(mean).div(std);

            double indicatorWeight = switch (input.indicator()) {
                case RISING -> 0.06;
                case STABLE -> 0.01;
                case VOLATILE -> 0.03;
                case FALLING -> -0.04;
                case UNPREDICTABLE -> 0.00;
            };

            double productBias = switch (input.productType()) {
                case OLIVE_OIL -> 1.10;
                case DATES -> 1.02;
                case CITRUS_FRUITS -> 0.98;
                case WHEAT -> 0.95;
                case TOMATOES -> 0.93;
                case PEPPERS -> 0.96;
            };

            double volumeEffect = Math.tanh(z.getFloat(1) / 3.0) * 0.02;

            double predicted = input.pricePerTon() * productBias * (1.0 + indicatorWeight + volumeEffect);

            double confidence = switch (input.indicator()) {
                case RISING -> 0.82;
                case STABLE -> 0.78;
                case FALLING -> 0.70;
                case VOLATILE -> 0.62;
                case UNPREDICTABLE -> 0.55;
            };

            predicted = Math.max(0, predicted);
            confidence = Math.max(0, Math.min(1, confidence));

            return new PricePrediction(
                    LocalDate.now().plusDays(30),
                    input.productType(),
                    predicted,
                    confidence,
                    modelName,
                    confidence < 0.60 ? PredictionStatus.LOW_CONFIDENCE : PredictionStatus.COMPLETED
            );
        } catch (Exception e) {
            log.error("Prediction failed", e);
            return new PricePrediction(LocalDate.now(), input.productType(), 0.0, 0.0, modelName, PredictionStatus.FAILED);
        }
    }

    @Override
    public List<PricePrediction> predictBatch(List<ExportData> inputs) {
        return inputs.stream().map(this::predictPrice).toList();
    }
}
