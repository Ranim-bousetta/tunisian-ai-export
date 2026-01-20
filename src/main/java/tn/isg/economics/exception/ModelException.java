package tn.isg.economics.exception;

/** Model load/inference errors. */
public class ModelException extends EconomicIntelligenceException {
    public ModelException(String message) { super(message); }
    public ModelException(String message, Throwable cause) { super(message, cause); }
}
