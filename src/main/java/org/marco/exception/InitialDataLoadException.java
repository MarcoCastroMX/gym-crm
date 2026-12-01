package org.marco.exception;

public class InitialDataLoadException extends IllegalStateException {
    public InitialDataLoadException(String message, Throwable cause) {
        super(message, cause);
    }
}
