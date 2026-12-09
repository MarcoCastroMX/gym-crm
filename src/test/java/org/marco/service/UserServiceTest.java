package org.marco.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.marco.user.model.User;
import org.marco.user.repository.JpaUserDao;
import org.marco.tools.PasswordGenerator;
import org.marco.tools.UsernameGenerator;
import org.marco.user.service.UserService;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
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
        User result = userService.createUser("Ana", "Lopez");

        //Assert
        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userDao, times(1)).save(userCaptor.capture());
        User savedUser = userCaptor.getValue();
        assertEquals("Ana", savedUser.getFirstName());
        assertEquals("Lopez", savedUser.getLastName());
        assertEquals("Ana.Lopez2", savedUser.getUsername());
        assertEquals("TestPass01", savedUser.getPassword());
        assertTrue(savedUser.isActive());
        assertSame(savedUser, result);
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
}
