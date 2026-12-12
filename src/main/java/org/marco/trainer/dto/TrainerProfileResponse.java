package org.marco.trainer.dto;

import org.marco.trainee.dto.TraineesListResponse;
import org.marco.trainingType.model.TrainingType;

import java.util.List;

public record TrainerProfileResponse(
        String firstName,
        String lastName,
        TrainingType specializacion,
        Boolean isActive,
        List<TraineesListResponse> trainees
) {
}
