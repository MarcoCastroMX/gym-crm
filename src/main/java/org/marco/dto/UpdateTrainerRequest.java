package org.marco.dto;

import org.marco.model.TrainingType;

public record UpdateTrainerRequest(
        String firstName,
        String lastName,
        TrainingType specialization
) {
}
