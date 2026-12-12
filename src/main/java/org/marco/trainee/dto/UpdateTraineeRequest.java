package org.marco.trainee.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record UpdateTraineeRequest(
        @NotBlank(message = "First name must not be blank")
        String firstName,

        @NotBlank(message = "Last name imust not be blank")
        String lastName,

        LocalDate dateOfBirth,
        String address,

        @NotNull(message = "IsActive flag must not be null")
        Boolean isActive
) {
}
