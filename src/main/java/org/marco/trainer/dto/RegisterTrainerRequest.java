package org.marco.trainer.dto;

import jakarta.validation.constraints.NotBlank;

public record RegisterTrainerRequest(
        @NotBlank(message = "First name required")
        String firstName,

        @NotBlank(message = "Last name required")
        String lastName,

        @NotBlank(message = "Specialization required")
        String specialization
) {
}
