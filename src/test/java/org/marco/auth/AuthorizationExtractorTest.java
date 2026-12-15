package org.marco.auth;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.marco.exception.AuthenticationException;
import org.marco.user.dto.LoginCredentials;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AuthorizationExtractorTest {
    private final AuthorizationExtractor extractor = new AuthorizationExtractor();

    @Test
    void extractAuthorization_whenCredentialsAreValid_returnsUsernameAndPassword() {
        //Arrange
        String header = authorizationHeader("Basic", "ana:clave");

        //Act
        LoginCredentials credentials = extractor.extractAuthorization(header);

        //Assert
        assertEquals("ana", credentials.username());
        assertEquals("clave", credentials.password());
    }

    @Test
    void extractAuthorization_whenSchemeIsLowercase_preservesColonsInPassword() {
        //Arrange
        String header = authorizationHeader("basic", "ana:clave:123");

        //Act
        LoginCredentials credentials = extractor.extractAuthorization(header);

        //Assert
        assertEquals("ana", credentials.username());
        assertEquals("clave:123", credentials.password());
    }

    @ParameterizedTest
    @MethodSource("invalidHeaders")
    void extractAuthorization_whenHeaderIsInvalid_throwsAuthenticationException(String header) {
        //Act
        Executable extract = () -> extractor.extractAuthorization(header);

        //Assert
        AuthenticationException exception = assertThrows(AuthenticationException.class, extract);
        assertEquals("Invalid credentials", exception.getMessage());
    }

    private static Stream<String> invalidHeaders() {
        return Stream.of(null, "", " ", "Basic", authorizationHeader("Bearer", "ana:clave"), "Basic !!!");
    }

    @ParameterizedTest
    @ValueSource(strings = {"ana", ":clave", "ana:", " :clave", "ana: "})
    void extractAuthorization_whenDecodedCredentialsAreInvalid_throwsAuthenticationException(String input) {
        //Arrange
        String header = authorizationHeader("Basic", input);

        //Act
        Executable extract = () -> extractor.extractAuthorization(header);

        //Assert
        AuthenticationException exception = assertThrows(AuthenticationException.class, extract);
        assertEquals("Invalid credentials", exception.getMessage());
    }

    private static String authorizationHeader(String scheme, String credentials) {
        String token = Base64.getEncoder().encodeToString(credentials.getBytes(StandardCharsets.UTF_8));
        return scheme + " " + token;
    }
}
