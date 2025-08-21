package org.databank.exception;

public class InsufficientCreditsException extends RuntimeException {
    public InsufficientCreditsException(String message) {
        super(message);
    }

    public InsufficientCreditsException(int required, int available) {
        super(String.format("Insufficient credits. Required: %d, Available: %d", required, available));
    }
}