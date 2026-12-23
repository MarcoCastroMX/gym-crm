package org.marco.user.controller;

import jakarta.validation.Valid;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.headers.Header;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.marco.GymFacade;
import org.marco.user.dto.LoginCredentials;
import org.marco.user.dto.LoginResponse;
import org.marco.user.dto.PasswordChangeRequest;
import org.marco.user.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Accounts", description = "Verify account credentials and update the current account's password.")
@RestController
public class UserController {

    private GymFacade gymFacade;
    private UserService userService;

    @Operation(
            summary = "Log in",
            description = "Verifies the username and password and returns a JWT access token.",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = LoginCredentials.class))))
    @SecurityRequirements
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Access token issued.",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = LoginResponse.class))),
            @ApiResponse(responseCode = "400", description = "The request body is missing, unreadable, or contains blank credentials.",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "500", description = "An unexpected error occurred.",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class)))
    })
    @ApiResponse(responseCode = "401", description = "Invalid credentials or temporarily locked account.",
            content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                    schema = @Schema(implementation = ProblemDetail.class)))
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(
            @Valid @RequestBody LoginCredentials loginCredentials){

        String token = userService.login(loginCredentials.username(),loginCredentials.password());
        return ResponseEntity.ok(new LoginResponse(token));
    }

    @Operation(
            summary = "Change the current user's password",
            description = "Updates the password for the authenticated account.",
            security = @SecurityRequirement(name = "bearerAuth"),
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    description = "The newPassword field must be nonblank.",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = PasswordChangeRequest.class),
                            examples = @ExampleObject(value = "{\"newPassword\":\"ExamplePass42\"}"))))
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Password changed.",
                    content = @Content),
            @ApiResponse(responseCode = "400", description = "The request body is invalid or the new password is missing or blank.",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "401", description = "Missing or invalid Bearer token.",
                    headers = @Header(name = "WWW-Authenticate", description = "Bearer authentication challenge.",
                            schema = @Schema(type = "string"))),
            @ApiResponse(responseCode = "404", description = "The authenticated account could not be found.",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "500", description = "An unexpected error occurred.",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class)))
    })
    @PutMapping("/users/me/password")
    public ResponseEntity<Void> changePassword(
            @Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt,
            @RequestBody PasswordChangeRequest passwordChangeRequest){

        gymFacade.changeUserPassword(jwt.getSubject(),passwordChangeRequest.newPassword());
        return new ResponseEntity<>(HttpStatus.OK);
    }

    @Operation(
            summary = "Log out",
            description = "Revokes the Bearer token presented in this request.",
            security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "The access token was revoked.", content = @Content),
            @ApiResponse(responseCode = "401", description = "Missing or invalid Bearer token.",
                    headers = @Header(name = "WWW-Authenticate", description = "Bearer authentication challenge.",
                            schema = @Schema(type = "string"))),
            @ApiResponse(responseCode = "500", description = "An unexpected error occurred.",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class)))
    })
    @PostMapping("/logout")
    public ResponseEntity<Void> performLogout(
            @Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt,
            @Parameter(hidden = true) HttpServletRequest request,
            @Parameter(hidden = true) HttpServletResponse response) {
        userService.logout(jwt, request, response);
        return ResponseEntity.noContent().build();
    }

    @Autowired
    public void setGymFacade(GymFacade gymFacade){
        this.gymFacade = gymFacade;
    }

    @Autowired
    public void setUserService(UserService userService){
        this.userService = userService;
    }


}
