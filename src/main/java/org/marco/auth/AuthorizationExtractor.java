package org.marco.auth;

import org.marco.exception.AuthenticationException;
import org.marco.user.dto.LoginCredentials;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

@Component
public class AuthorizationExtractor {

    public LoginCredentials extractAuthorization(String header) {
        if (header == null || header.isBlank()) {
            throw new AuthenticationException();
        }

        String normalizedHeader = header.strip();
        int separator = normalizedHeader.indexOf(' ');
        if (separator < 0 || !"Basic".equalsIgnoreCase(normalizedHeader.substring(0, separator))) {
            throw new AuthenticationException();
        }

        String encodedCredentials = normalizedHeader.substring(separator).strip();
        if (encodedCredentials.isEmpty()) {
            throw new AuthenticationException();
        }

        byte[] decodedBytes;
        try {
            decodedBytes = Base64.getDecoder().decode(encodedCredentials);
        } catch (IllegalArgumentException e) {
            throw new AuthenticationException();
        }

        String decodedCredentials = new String(decodedBytes, StandardCharsets.UTF_8);
        int colon = decodedCredentials.indexOf(':');
        if (colon < 0) {
            throw new AuthenticationException();
        }

        String username = decodedCredentials.substring(0, colon);
        String password = decodedCredentials.substring(colon + 1);
        if (username.isBlank() || password.isBlank()) {
            throw new AuthenticationException();
        }

        return new LoginCredentials(username, password);
    }
}
