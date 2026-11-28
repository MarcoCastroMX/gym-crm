package org.marco.dto;

import java.time.LocalDate;

public record UpdateTraineeRequest(
        String firstName,
        String lastName,
        String password,
        LocalDate dateOfBirth,
        String address
) {
}
