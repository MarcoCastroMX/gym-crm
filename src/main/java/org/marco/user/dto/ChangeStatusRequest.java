package org.marco.user.dto;

import jakarta.validation.constraints.NotNull;

public record ChangeStatusRequest(
        @NotNull(message = "New active status must not be null")
        Boolean isActive
) {
}
