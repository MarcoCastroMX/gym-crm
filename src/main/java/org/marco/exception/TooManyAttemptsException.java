package org.marco.exception;

import org.springframework.security.authentication.BadCredentialsException;

public class TooManyAttemptsException extends BadCredentialsException {
    public TooManyAttemptsException(String message) {
        super(message);
    }
}
