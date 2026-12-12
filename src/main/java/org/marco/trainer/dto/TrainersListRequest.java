package org.marco.trainer.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record TrainersListRequest(
        @NotNull(message = "Trainer usernames list must not be null")
        List<@NotBlank(message = "Username must not be blank") String> usernames
) {
}
