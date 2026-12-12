package org.marco.trainer.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.marco.trainingType.model.TrainingType;

public record UpdateTrainerRequest(
        @NotBlank(message = "First name must not be blank")
        String firstName,

        @NotBlank(message = "Last name imust not be blank")
        String lastName,

        TrainingType specialization,

        @NotNull(message = "IsActive flag must not be null")
        Boolean isActive
) {
}
