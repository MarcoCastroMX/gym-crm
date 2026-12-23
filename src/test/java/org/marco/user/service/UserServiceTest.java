package org.marco.user.service;

import java.time.Duration;
import org.marco.exception.TooManyAttemptsException;
import org.marco.tools.BruteForceProtectionService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.marco.user.dto.CreatedUser;
import org.mockito.Spy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.function.Executable;
import org.marco.auth.JwtTestSupport;
import org.marco.exception.EntityNotFoundException;
import org.marco.revokedToken.service.RevokedTokenService;
import org.marco.user.model.User;
import org.marco.user.repository.JpaUserDao;
import org.marco.tools.PasswordGenerator;
import org.marco.tools.UsernameGenerator;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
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

    @Mock
    private RevokedTokenService revokedTokenService;

    @Mock private AuthenticationManager authenticationManager;
    @Mock private JwtEncoder jwtEncoder;
    @Mock private BruteForceProtectionService bruteForceProtectionService;

    @Test
    void login_authenticatesAndIssuesToken() {
        when(authenticationManager.authenticate(any())).thenReturn(
                UsernamePasswordAuthenticationToken.authenticated(
                        "Ana.Lopez", null, List.of()));
        when(jwtEncoder.encode(any())).thenReturn(JwtTestSupport.jwt("Ana.Lopez"));
        assertEquals(JwtTestSupport.jwt("Ana.Lopez").getTokenValue(), userService.login("Ana.Lopez", "password"));
        var credentials = ArgumentCaptor.forClass(Authentication.class);
        verify(authenticationManager).authenticate(credentials.capture());
        assertEquals("Ana.Lopez", credentials.getValue().getName());
        assertEquals("password", credentials.getValue().getCredentials());
        var parameters = ArgumentCaptor.forClass(JwtEncoderParameters.class);
        verify(jwtEncoder).encode(parameters.capture());
        var claims = parameters.getValue().getClaims();
        assertEquals("Ana.Lopez", claims.getSubject());
        assertEquals("gym-crm", claims.getClaims().get("iss"));
        assertEquals(3600, Duration.between(claims.getIssuedAt(), claims.getExpiresAt()).getSeconds());
        assertTrue(claims.getId() != null && !claims.getId().isBlank());
        verify(bruteForceProtectionService).loginSucceeded("Ana.Lopez");
    }

    @Test
    void login_badCredentialsCountsFailureWithoutIssuingToken() {
        when(authenticationManager.authenticate(any())).thenThrow(
                new BadCredentialsException("Invalid credentials"));
        assertThrows(BadCredentialsException.class,
                () -> userService.login("Ana.Lopez", "wrong"));
        verify(bruteForceProtectionService).loginFailed("Ana.Lopez");
        verify(bruteForceProtectionService, never()).loginSucceeded(any());
        verifyNoInteractions(jwtEncoder);
    }

    @Test
    void login_authenticationSystemFailureDoesNotCountAttemptOrIssueToken() {
        var failure = new IllegalStateException("Authentication backend unavailable");
        when(authenticationManager.authenticate(any())).thenThrow(failure);

        var thrown = assertThrows(IllegalStateException.class,
                () -> userService.login("Ana.Lopez", "ExamplePass42"));

        assertSame(failure, thrown);
        verify(bruteForceProtectionService, never()).loginFailed(any());
        verify(bruteForceProtectionService, never()).loginSucceeded(any());
        verifyNoInteractions(jwtEncoder);
    }

    @Test
    void login_blockedAccountDoesNotAuthenticate() {
        when(bruteForceProtectionService.isBlocked("Ana.Lopez")).thenReturn(true);
        assertThrows(TooManyAttemptsException.class,
                () -> userService.login("Ana.Lopez", "password"));
        verifyNoInteractions(authenticationManager, jwtEncoder);
    }

    @InjectMocks
    private UserService userService;

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void logout_revokesPresentedTokenAndClearsAuthentication() {
        var jwt = JwtTestSupport.jwt("Ana.Lopez");
        var context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(new JwtAuthenticationToken(jwt, List.of()));
        SecurityContextHolder.setContext(context);

        userService.logout(jwt, new MockHttpServletRequest(), new MockHttpServletResponse());

        verify(revokedTokenService).revokedToken(jwt.getId(), Date.from(jwt.getExpiresAt()));
        assertNull(SecurityContextHolder.getContext().getAuthentication());
    }

    @Test
    void logout_withoutAuthentication_rejectsInvalidStateBeforeRevoking() {
        SecurityContextHolder.clearContext();
        var jwt = JwtTestSupport.jwt("Ana.Lopez");
        var request = new MockHttpServletRequest();
        var response = new MockHttpServletResponse();

        var exception = assertThrows(IllegalStateException.class, () -> userService.logout(jwt, request, response));

        assertEquals("Logout requires an authenticated security context", exception.getMessage());
        verifyNoInteractions(revokedTokenService);
    }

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
