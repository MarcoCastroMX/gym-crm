package org.marco.user.dto;

import jakarta.validation.constraints.NotBlank;

public record PasswordChangeRequest(
        @NotBlank(message = "New password required")
        String newPassword
) {
}
