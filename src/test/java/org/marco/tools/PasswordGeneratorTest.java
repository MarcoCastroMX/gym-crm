package org.marco.tools;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PasswordGeneratorTest {

    @Test
    void generatePassword_hasTenCharacters() {
        //Arrange
        PasswordGenerator generator = new PasswordGenerator();
        int expectedLength = 10;

        //Act
        String password = generator.generatePassword();

        //Assert
        assertEquals(expectedLength, password.length());
    }

    @Test
    void generatePassword_containsOnlyLettersAndDigits() {
        //Arrange
        PasswordGenerator generator = new PasswordGenerator();
        String allowedCharacters = "[A-Za-z0-9]+";

        //Act
        String password = generator.generatePassword();

        //Assert
        assertTrue(password.matches(allowedCharacters));
    }

}
