package tn.isg.economics.exception;

/** Report generation errors. */
public class ReportException extends EconomicIntelligenceException {
    public ReportException(String message) { super(message); }
    public ReportException(String message, Throwable cause) { super(message, cause); }
}
