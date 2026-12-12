package org.marco.trainer.dto;

import org.marco.trainee.dto.TraineesListResponse;
import org.marco.trainingType.model.TrainingType;

import java.util.List;

public record UpdateTrainerProfileResponse(
        String username,
        String firstName,
        String lastName,
        TrainingType specialization,
        Boolean isActive,
        List<TraineesListResponse> trainees
) {
}
