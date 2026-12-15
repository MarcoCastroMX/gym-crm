package org.marco.user.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.marco.GymFacade;
import org.marco.auth.AuthenticationService;
import org.marco.auth.AuthorizationExtractor;
import org.marco.exception.GlobalExcepcionHandler;
import org.marco.user.dto.LoginCredentials;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import tools.jackson.databind.json.JsonMapper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.standaloneSetup;

@ExtendWith(MockitoExtension.class)
class UserControllerTest {
    private static final String AUTHORIZATION = "Basic test-token";
    private static final LoginCredentials CREDENTIALS = new LoginCredentials("Ana.Lopez", "OldPass01");
    private static final String PASSWORD_URL = "/users/me/password";
    private static final JsonMapper JSON = JsonMapper.builder().build();

    @Mock
    private GymFacade facade;

    @Mock
    private AuthenticationService auth;

    @Mock
    private AuthorizationExtractor extractor;

    @InjectMocks
    private UserController controller;

    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = standaloneSetup(controller).setControllerAdvice(new GlobalExcepcionHandler()).build();
    }

    @ParameterizedTest
    @CsvSource({"true, 200", "false, 401"})
    void login_returnsStatusFromAuthenticationResult(boolean authorized, int expectedStatus) throws Exception {
        //Arrange
        when(extractor.extractAuthorization(AUTHORIZATION)).thenReturn(CREDENTIALS);
        when(auth.authorize(CREDENTIALS.username(), CREDENTIALS.password())).thenReturn(authorized);

        //Act
        MvcResult result = mvc.perform(get("/login")
                .header(HttpHeaders.AUTHORIZATION, AUTHORIZATION)).andReturn();

        //Assert
        assertEquals(expectedStatus, result.getResponse().getStatus());
        if (authorized) {
            assertEquals("", result.getResponse().getContentAsString());
        } else {
            assertEquals("Basic realm=\"gym-crm\"", result.getResponse().getHeader(HttpHeaders.WWW_AUTHENTICATE));
            var problem = JSON.readTree(result.getResponse().getContentAsString());
            assertEquals(401, problem.path("status").intValue());
            assertEquals("Unauthorized", problem.path("title").stringValue());
            assertEquals("Invalid credentials", problem.path("detail").stringValue());
        }
        var calls = inOrder(extractor, auth);
        calls.verify(extractor).extractAuthorization(AUTHORIZATION);
        calls.verify(auth).authorize(CREDENTIALS.username(), CREDENTIALS.password());
        verifyNoInteractions(facade);
    }

    @Test
    void changePassword_passesCredentialsAndNewPasswordToFacade() throws Exception {
        //Arrange
        String body = """
                {"newPassword":"NewPass01"}
                """;
        when(extractor.extractAuthorization(AUTHORIZATION)).thenReturn(CREDENTIALS);

        //Act
        MvcResult result = mvc.perform(put(PASSWORD_URL)
                .header(HttpHeaders.AUTHORIZATION, AUTHORIZATION)
                .contentType(MediaType.APPLICATION_JSON)
                .content(body)).andReturn();

        //Assert
        assertEquals(200, result.getResponse().getStatus());
        assertEquals("", result.getResponse().getContentAsString());
        var calls = inOrder(extractor, facade);
        calls.verify(extractor).extractAuthorization(AUTHORIZATION);
        calls.verify(facade).changeUserPassword(CREDENTIALS.username(), CREDENTIALS.password(), "NewPass01");
        verifyNoInteractions(auth);
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "{\"newPassword\":"})
    void changePassword_rejectsUnreadableBodyBeforeCallingDependencies(String body) throws Exception {
        //Arrange
        var request = put(PASSWORD_URL)
                .header(HttpHeaders.AUTHORIZATION, AUTHORIZATION)
                .contentType(MediaType.APPLICATION_JSON)
                .content(body);

        //Act
        MvcResult result = mvc.perform(request).andReturn();

        //Assert
        assertEquals(400, result.getResponse().getStatus());
        assertInstanceOf(HttpMessageNotReadableException.class, result.getResolvedException());
        verifyNoInteractions(extractor, auth, facade);
    }
}
