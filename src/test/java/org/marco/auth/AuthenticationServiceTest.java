package org.marco.auth;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.marco.user.model.User;
import org.marco.user.repository.UserDao;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthenticationServiceTest {

    private static final String USERNAME = "Ana.Lopez";
    private static final String PASSWORD = "test-pass1";

    @Mock
    private UserDao userDao;

    private AuthenticationService authenticationService;

    @BeforeEach
    void setUp() {
        authenticationService = new AuthenticationService();
        authenticationService.setUserDao(userDao);
    }

    @Test
    void authorize_returnsTrue_whenPasswordMatches() {
        //Arrange
        User user = new User("Ana", "Lopez", USERNAME, PASSWORD);
        when(userDao.findByUsername(USERNAME)).thenReturn(Optional.of(user));

        //Act
        boolean authorized = authenticationService.authorize(USERNAME, PASSWORD);

        //Assert
        assertTrue(authorized);
    }

    @Test
    void authorize_returnsFalse_whenPasswordDoesNotMatch() {
        //Arrange
        User user = new User("Ana", "Lopez", USERNAME, PASSWORD);
        when(userDao.findByUsername(USERNAME)).thenReturn(Optional.of(user));

        //Act
        boolean authorized = authenticationService.authorize(USERNAME, "wrong-pass");

        //Assert
        assertFalse(authorized);
    }

    @Test
    void authorize_returnsFalse_whenInactiveUserSuppliesCorrectPassword() {
        //Arrange
        User user = new User("Paul", "McCartney", USERNAME, PASSWORD);
        user.setActive(false);
        when(userDao.findByUsername(USERNAME)).thenReturn(Optional.of(user));

        //Act
        boolean authorized = authenticationService.authorize(USERNAME, PASSWORD);

        //Assert
        assertFalse(authorized);
    }

    @Test
    void authorize_returnsFalse_whenUserDoesNotExist() {
        //Arrange
        when(userDao.findByUsername(USERNAME)).thenReturn(Optional.empty());

        //Act
        boolean authorized = authenticationService.authorize(USERNAME, PASSWORD);

        //Assert
        assertFalse(authorized);
    }
}
