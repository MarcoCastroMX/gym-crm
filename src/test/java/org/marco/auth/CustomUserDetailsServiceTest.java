package org.marco.auth;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.marco.user.model.User;
import org.marco.user.repository.UserDao;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CustomUserDetailsServiceTest {
    private final UserDao dao = mock(UserDao.class);
    private final CustomUserDetailsService service = new CustomUserDetailsService();

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void loadUser_preservesCredentialsAndAccountStatus(boolean active) {
        //Arrange
        service.setUserDao(dao);
        User user = new User("Ana", "Lopez", "Ana.Lopez", "encoded-password");
        user.setActive(active);
        when(dao.findByUsername("Ana.Lopez")).thenReturn(Optional.of(user));

        //Act
        var details = service.loadUserByUsername("Ana.Lopez");

        //Assert
        assertEquals("Ana.Lopez", details.getUsername());
        assertEquals("encoded-password", details.getPassword());
        assertEquals(active, details.isEnabled());
    }

    @Test
    void loadUser_rejectsUnknownUsername() {
        //Arrande
        service.setUserDao(dao);
        when(dao.findByUsername("unknown")).thenReturn(Optional.empty());

        //Act & Assert
        assertThrows(UsernameNotFoundException.class, () -> service.loadUserByUsername("unknown"));
    }
}
