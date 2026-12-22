package org.marco.user.service;

import org.marco.user.dto.CreatedUser;
import org.mockito.Spy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.function.Executable;
import org.marco.exception.EntityNotFoundException;
import org.marco.user.model.User;
import org.marco.user.repository.JpaUserDao;
import org.marco.tools.PasswordGenerator;
import org.marco.tools.UsernameGenerator;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private JpaUserDao userDao;

    @Mock
    private UsernameGenerator usernameGenerator;

    @Mock
    private PasswordGenerator passwordGenerator;

    @Spy
    private PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @InjectMocks
    private UserService userService;

    @Test
    void createUser_savesAndReturnsUserWithGeneratedCredentials() {
        //Arrange
        when(usernameGenerator.generateValidUsername("Ana", "Lopez"))
                .thenReturn("Ana.Lopez2");
        when(passwordGenerator.generatePassword()).thenReturn("TestPass01");
        when(userDao.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        //Act
        CreatedUser result = userService.createUser("Ana", "Lopez");

        //Assert
        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userDao, times(1)).save(userCaptor.capture());
        User savedUser = userCaptor.getValue();
        assertEquals("Ana", savedUser.getFirstName());
        assertEquals("Lopez", savedUser.getLastName());
        assertEquals("Ana.Lopez2", savedUser.getUsername());
        assertEquals("TestPass01", result.rawPassword());
        assertTrue(passwordEncoder.matches(result.rawPassword(), savedUser.getPassword()));
        assertTrue(savedUser.isActive());
        assertSame(savedUser, result.user());
    }

    @Test
    void createUser_whenSaveFails_propagatesException() {
        //Arrange
        when(usernameGenerator.generateValidUsername("Ana", "Lopez"))
                .thenReturn("Ana.Lopez2");
        when(passwordGenerator.generatePassword()).thenReturn("TestPass01");
        IllegalStateException expectedException = new IllegalStateException("Save failed");
        doThrow(expectedException).when(userDao).save(any(User.class));

        //Act & Assert
        IllegalStateException actualException = assertThrows(
                IllegalStateException.class,
                () -> userService.createUser("Ana", "Lopez"));
        assertSame(expectedException, actualException);
    }

    @Test
    void changeUserPassword_whenUserExists_updatesAndReturnsSameUser() {
        //Arrange
        User user = new User("Ana", "Lopez", "Ana.Lopez", "OldPass01");
        when(userDao.findByUsername("Ana.Lopez")).thenReturn(Optional.of(user));

        //Act
        User result = userService.changeUserPassword("Ana.Lopez", "NewPass01");

        //Assert
        assertSame(user, result);
        assertTrue(passwordEncoder.matches("NewPass01", result.getPassword()));
        assertEquals("Ana.Lopez", result.getUsername());
        verify(userDao).findByUsername("Ana.Lopez");
    }

    @Test
    void changeUserPassword_whenUserDoesNotExist_throwsEntityNotFoundException() {
        //Arrange
        when(userDao.findByUsername("Ana.Lopez")).thenReturn(Optional.empty());

        //Act
        Executable change = () -> userService.changeUserPassword("Ana.Lopez", "NewPass01");

        //Assert
        assertThrows(EntityNotFoundException.class, change);
        verify(userDao).findByUsername("Ana.Lopez");
        verify(userDao, never()).save(any(User.class));
    }
}
