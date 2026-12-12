package org.marco.training.dto;

import org.marco.trainingType.model.TrainingType;

import java.time.LocalDate;

public record TrainerTrainingListResponse(
        String name,
        LocalDate date,
        TrainingType type,
        Integer duration,
        String trainee
) {
}
