package tn.isg.economics.ai;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import tn.isg.economics.annotation.AIService;
import tn.isg.economics.exception.ModelException;
import tn.isg.economics.model.ExportData;
import tn.isg.economics.service.PredictionService;

import java.util.Objects;

/** Base class for AI models (inheritance + polymorphism). */
@AIService(provider = "Base", version = "1.0")
public abstract class BaseAIModel implements PredictionService {
    protected static final Logger log = LoggerFactory.getLogger(BaseAIModel.class);

    protected final String modelName;
    protected boolean isLoaded;

    protected BaseAIModel(String modelName) {
        this.modelName = modelName;
    }

    public abstract void loadModel() throws ModelException;
    public abstract void unloadModel();

    protected void validateInput(ExportData input) {
        Objects.requireNonNull(input, "input cannot be null");
        if (!isLoaded) throw new IllegalStateException("Model not loaded: call loadModel() first");
    }

    @Override
    public double getModelAccuracy() { return 0.75; }
}
