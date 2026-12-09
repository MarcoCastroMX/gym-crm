package org.marco.trainee.dto;

import java.time.LocalDate;

public record UpdateTraineeRequest(
        String firstName,
        String lastName,
        LocalDate dateOfBirth,
        String address
) {
}
