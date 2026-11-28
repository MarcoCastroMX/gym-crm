package org.marco.tools;

import org.springframework.stereotype.Component;

import java.security.SecureRandom;

@Component
public class PasswordGenerator {
    private final SecureRandom RANDOM = new SecureRandom();
    private final String ALPHABET =
            "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";

    public String generatePassword() {
        StringBuilder password = new StringBuilder(10);
        for (int i = 0; i < 10; i++) {
            char character = ALPHABET.charAt(RANDOM.nextInt(ALPHABET.length()));
            password.append(character);
        }
        return password.toString();
    }
}
