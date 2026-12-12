package org.marco.trainee.dto;

import org.marco.trainer.dto.TrainersListResponse;

import java.time.LocalDate;
import java.util.List;

public record TraineeProfileResponse(
        String firstName,
        String lastName,
        LocalDate dateOfBirth,
        String address,
        Boolean isActive,
        List<TrainersListResponse> trainers
) {
}
