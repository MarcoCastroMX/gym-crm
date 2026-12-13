package org.marco.exception;

public class InactiveTrainerException extends RuntimeException {
    public InactiveTrainerException(String username) {
        super("Trainer " + username + " is not available for trainings");
    }
}