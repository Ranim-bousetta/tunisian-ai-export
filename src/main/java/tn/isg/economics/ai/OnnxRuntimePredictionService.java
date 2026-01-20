package tn.isg.economics.ai;

import ai.onnxruntime.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import tn.isg.economics.annotation.AIService;
import tn.isg.economics.exception.ModelException;
import tn.isg.economics.model.ExportData;
import tn.isg.economics.model.PricePrediction;
import tn.isg.economics.model.PredictionStatus;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * Optional ONNX Runtime service (requires env ONNX_MODEL_PATH to really run).
 */
@AIService(provider = "ONNX Runtime", version = "1.18.0")
public class OnnxRuntimePredictionService extends BaseAIModel {
    private static final Logger log = LoggerFactory.getLogger(OnnxRuntimePredictionService.class);

    private OrtEnvironment env;
    private OrtSession session;

    public OnnxRuntimePredictionService() {
        super("ONNX-Price-Predictor");
    }

    @Override
    public void loadModel() throws ModelException {
        String modelPath = System.getenv("ONNX_MODEL_PATH");
        if (modelPath == null || modelPath.isBlank()) {
            log.warn("ONNX_MODEL_PATH not set; ONNX service disabled.");
            isLoaded = false;
            return;
        }

        try {
            env = OrtEnvironment.getEnvironment();
            session = env.createSession(modelPath, new OrtSession.SessionOptions());
            isLoaded = true;
            log.info("ONNX model loaded: {}", modelPath);
        } catch (Exception e) {
            throw new ModelException("Failed to load ONNX model", e);
        }
    }

    @Override
    public void unloadModel() {
        try {
            if (session != null) session.close();
        } catch (Exception e) {
            log.warn("Error closing ONNX session", e);
        }
        isLoaded = false;
    }

    @Override
    public PricePrediction predictPrice(ExportData input) {
        validateInput(input);
        try {
            float[][] data = new float[][]{{(float) input.pricePerTon(), (float) input.volume()}};
            String inputName = session.getInputNames().iterator().next();

            try (OnnxTensor tensor = OnnxTensor.createTensor(env, data);
                 OrtSession.Result result = session.run(Map.of(inputName, tensor))) {

                Object out = result.get(0).getValue();
                double predicted = extractFirstNumber(out, input.pricePerTon());
                double confidence = 0.75;

                return new PricePrediction(LocalDate.now().plusDays(30), input.productType(),
                        predicted, confidence, modelName, PredictionStatus.COMPLETED);
            }
        } catch (Exception e) {
            log.error("ONNX inference failed", e);
            return new PricePrediction(LocalDate.now(), input.productType(),
                    0.0, 0.0, modelName, PredictionStatus.FAILED);
        }
    }

    @Override
    public List<PricePrediction> predictBatch(List<ExportData> inputs) {
        return inputs.stream().map(this::predictPrice).toList();
    }

    private static double extractFirstNumber(Object onnxValue, double fallback) {
        if (onnxValue instanceof float[] arr && arr.length > 0) return arr[0];
        if (onnxValue instanceof float[][] arr && arr.length > 0 && arr[0].length > 0) return arr[0][0];
        if (onnxValue instanceof double[] arr && arr.length > 0) return arr[0];
        if (onnxValue instanceof double[][] arr && arr.length > 0 && arr[0].length > 0) return arr[0][0];
        return fallback;
    }
}
