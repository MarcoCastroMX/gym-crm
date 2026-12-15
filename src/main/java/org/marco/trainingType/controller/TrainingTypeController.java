package org.marco.trainingType.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.headers.Header;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.marco.GymFacade;
import org.marco.auth.AuthorizationExtractor;
import org.marco.trainingType.model.TrainingType;
import org.marco.user.dto.LoginCredentials;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "Training types", description = "Browse the training types available in the catalog.")
@RestController
public class TrainingTypeController {

    private GymFacade gymFacade;
    private AuthorizationExtractor authorizationExtractor;

    @Operation(
            summary = "List training types",
            description = "Returns the IDs and names in the training type catalog. An empty catalog returns an empty array.",
            security = @SecurityRequirement(name = "basicAuth"))
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Training types retrieved.",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            array = @ArraySchema(schema = @Schema(implementation = TrainingType.class)))),
            @ApiResponse(responseCode = "401", description = "Missing or invalid credentials.",
                    headers = @Header(name = "WWW-Authenticate", description = "HTTP Basic authentication challenge.",
                            schema = @Schema(type = "string")),
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "500", description = "An unexpected error occurred.",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class)))
    })
    @GetMapping("/types")
    public ResponseEntity<List<TrainingType>> getTrainingTypes(
            @Parameter(hidden = true)
            @RequestHeader(name = "Authorization", defaultValue = "") String authorization){

        LoginCredentials credentials = authorizationExtractor.extractAuthorization(authorization);
        List<TrainingType> response = gymFacade.getAllTrainingTypes(credentials.username(), credentials.password());

        return ResponseEntity.ok(response);
    }

    @Autowired
    public void setGymFacade(GymFacade gymFacade){
        this.gymFacade = gymFacade;
    }

    @Autowired
    public void setAuthorizationExtractor(AuthorizationExtractor authorizationExtractor){
        this.authorizationExtractor = authorizationExtractor;
    }
}
