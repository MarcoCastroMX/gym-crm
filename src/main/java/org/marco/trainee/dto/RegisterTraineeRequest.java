package org.marco.trainee.dto;

import jakarta.validation.constraints.NotBlank;

public record RegisterTraineeRequest(
        @NotBlank(message = "First name required")
        String firstName,

        @NotBlank(message = "Last name required")
        String lastName,

        String dateOfBirth,
        String address

) {
}
