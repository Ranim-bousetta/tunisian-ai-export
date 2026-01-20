package tn.isg.economics.exception;

/** Repository/data access errors. */
public class DataAccessException extends EconomicIntelligenceException {
    public DataAccessException(String message) { super(message); }
    public DataAccessException(String message, Throwable cause) { super(message, cause); }
}
