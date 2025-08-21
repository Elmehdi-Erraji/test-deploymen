package org.databank.exception;

public class ExportLimitExceededException extends RuntimeException {
    public ExportLimitExceededException(String message) {
        super(message);
    }

    public ExportLimitExceededException(int requested, int limit) {
        super(String.format("Export limit exceeded. Requested: %d, Limit: %d", requested, limit));
    }
}