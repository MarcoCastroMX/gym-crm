package org.marco.user.dto;

import org.marco.user.model.User;

public record CreatedUser(
        User user,
        String rawPassword
) {
}
