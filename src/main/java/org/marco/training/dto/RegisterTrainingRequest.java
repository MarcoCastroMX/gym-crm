package org.marco.training.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record RegisterTrainingRequest(
        @NotBlank(message = "Trainee username must not be blank")
        String traineeUsername,

        @NotBlank(message = "Trainer username must not be blank")
        String trainerUsername,

        @NotBlank(message = "Training name must not be blank")
        String name,

        @NotBlank(message = "Training type must not be blank")
        String type,

        @NotNull(message = "Training date must not be null")
        LocalDate date,

        @NotNull(message = "Training duration must not be null")
        Integer duration
) {
}
