package org.marco.user.controller;

import org.mockito.Mockito;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.marco.auth.JwtTestSupport;
import org.marco.user.service.UserService;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.same;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.marco.GymFacade;
import org.marco.exception.GlobalExcepcionHandler;
import org.marco.exception.TooManyAttemptsException;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import tools.jackson.databind.json.JsonMapper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.standaloneSetup;

@ExtendWith(MockitoExtension.class)
class UserControllerTest {
    private static final Jwt JWT = JwtTestSupport.jwt("Ana.Lopez");
    private static final String PASSWORD_URL = "/users/me/password";
    private static final JsonMapper JSON = JsonMapper.builder().build();

    @Mock
    private GymFacade facade;

    @Mock
    private UserService userService;

    @InjectMocks
    private UserController controller;

    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = standaloneSetup(controller)
                .setCustomArgumentResolvers(JwtTestSupport.principal(JWT))
                .setControllerAdvice(new GlobalExcepcionHandler()).build();
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void login_wrongPasswordAndDisabledAccountReturnSameProblemDetail(boolean disabled) throws Exception {
        var failure = disabled
                ? new DisabledException("Account is disabled")
                : new BadCredentialsException("Password does not match");
        when(userService.login("Ana.Lopez", "ExamplePass42")).thenThrow(failure);

        var response = mvc.perform(post("/login").contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"username":"Ana.Lopez","password":"ExamplePass42"}
                        """)).andReturn().getResponse();

        assertEquals(401, response.getStatus());
        assertEquals(MediaType.APPLICATION_PROBLEM_JSON_VALUE, response.getContentType());
        var problem = JSON.readTree(response.getContentAsString());
        assertEquals("Invalid credentials", problem.path("detail").stringValue());
        assertTrue(problem.path("accessToken").isMissingNode());
    }

    @Test
    void login_blockedAccountReturnsUnauthorizedProblemDetail() throws Exception {
        String message = "You have been temporarily locked due to too many failed login attempts";
        when(userService.login("Ana.Lopez", "ExamplePass42"))
                .thenThrow(new TooManyAttemptsException(message));

        var response = mvc.perform(post("/login").contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"username":"Ana.Lopez","password":"ExamplePass42"}
                        """)).andReturn().getResponse();

        assertEquals(401, response.getStatus());
        assertEquals(MediaType.APPLICATION_PROBLEM_JSON_VALUE, response.getContentType());
        var problem = JSON.readTree(response.getContentAsString());
        assertEquals(message, problem.path("detail").stringValue());
        assertTrue(problem.path("accessToken").isMissingNode());
    }

    @Test
    void login_malformedJsonReturnsBadRequestWithoutCallingService() throws Exception {
        var response = mvc.perform(post("/login").contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":")).andReturn().getResponse();

        assertEquals(400, response.getStatus());
        assertEquals("Request body is missing or unreadable",
                JSON.readTree(response.getContentAsString()).path("detail").stringValue());
        verifyNoInteractions(userService);
    }

    @ParameterizedTest
    @ValueSource(strings = {"{}", "{\"username\":\"Ana.Lopez\"}", "{\"username\":\" \",\"password\":\" \"}"})
    void login_missingCredentialsReturnsBadRequest(String body) throws Exception {
        var result = mvc.perform(post("/login").contentType(MediaType.APPLICATION_JSON).content(body)).andReturn();
        assertEquals(400, result.getResponse().getStatus());
        verifyNoInteractions(userService);
    }

    @Test
    void login_returnsAccessToken() throws Exception {
        when(userService.login("Ana.Lopez", "OldPass01")).thenReturn("signed-token");

        MvcResult result = mvc.perform(post("/login").contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"username":"Ana.Lopez","password":"OldPass01"}
                        """)).andReturn();

        assertEquals(200, result.getResponse().getStatus());
        assertEquals("signed-token", JSON.readTree(result.getResponse().getContentAsString()).path("accessToken").stringValue());
        verify(userService).login("Ana.Lopez", "OldPass01");
        verifyNoInteractions(facade);
    }

    @Test
    void logout_passesJwtToServiceAndReturnsNoContent() throws Exception {
        MvcResult result = mvc.perform(post("/logout")).andReturn();

        assertEquals(204, result.getResponse().getStatus());
        assertEquals("", result.getResponse().getContentAsString());
        verify(userService).logout(same(JWT), any(), any());
    }

    @Test
    void logout_whenRevocationFails_returnsGenericServerError() throws Exception {
        doThrow(new IllegalStateException("Storage unavailable"))
                .when(userService).logout(same(JWT), any(), any());

        MvcResult result = mvc.perform(post("/logout")).andReturn();

        assertEquals(500, result.getResponse().getStatus());
        assertEquals("An unexpected error occurred",
                JSON.readTree(result.getResponse().getContentAsString()).path("detail").stringValue());
    }

    @Test
    void changePassword_passesSubjectAndNewPasswordToFacade() throws Exception {
        //Arrange
        String body = """
                {"newPassword":"NewPass01"}
                """;

        //Act
        MvcResult result = mvc.perform(put(PASSWORD_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .content(body)).andReturn();

        //Assert
        assertEquals(200, result.getResponse().getStatus());
        assertEquals("", result.getResponse().getContentAsString());
        verify(facade).changeUserPassword("Ana.Lopez", "NewPass01");
        verifyNoInteractions(userService);
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "{\"newPassword\":"})
    void changePassword_rejectsUnreadableBodyBeforeCallingDependencies(String body) throws Exception {
        //Arrange
        var request = put(PASSWORD_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .content(body);

        //Act
        MvcResult result = mvc.perform(request).andReturn();

        //Assert
        assertEquals(400, result.getResponse().getStatus());
        assertInstanceOf(HttpMessageNotReadableException.class, result.getResolvedException());
        verifyNoInteractions(userService, facade);
    }
}
