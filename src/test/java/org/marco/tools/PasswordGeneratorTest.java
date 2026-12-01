package org.marco.tools;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PasswordGeneratorTest {

    @Test
    void generatePassword_hasTenCharacters() {
        //Arrange
        PasswordGenerator passwordGenerator = new PasswordGenerator();
        int expectedLength = 10;

        //Act
        String password = passwordGenerator.generatePassword();

        //Assert
        assertEquals(expectedLength, password.length());
    }

    @Test
    void generatePassword_containsOnlyLettersAndDigits() {
        //Arrange
        PasswordGenerator passwordGenerator = new PasswordGenerator();
        String allowedCharacters = "[A-Za-z0-9]+";

        //Act
        String password = passwordGenerator.generatePassword();

        //Assert
        assertTrue(password.matches(allowedCharacters));
    }

    @Test
    void generatePassword_consecutivePasswordsAreDifferent() {
        //Arrange
        PasswordGenerator generator = new PasswordGenerator();

        //Act
        String first = generator.generatePassword();
        String second = generator.generatePassword();

        //Assert
        assertNotEquals(first, second);
    }
}
