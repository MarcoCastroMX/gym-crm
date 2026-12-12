package org.marco.trainer.dto;

import org.marco.trainingType.model.TrainingType;

public record TrainersListResponse(
        String username,
        String firstName,
        String lastName,
        TrainingType specialization
) {
}
