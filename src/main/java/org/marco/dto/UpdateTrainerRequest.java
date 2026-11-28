package org.marco.dto;

import org.marco.model.TrainingType;

public record UpdateTrainerRequest(
        String firstName,
        String lastName,
        String password,
        TrainingType specialization
) {
}
