package org.marco.training.controller;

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
import io.swagger.v3.oas.annotations.tags.Tag;
import org.marco.GymFacade;
import org.marco.training.dto.RegisterTrainingRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Trainings", description = "Create training records for trainees and trainers.")
@RestController
public class TrainingController {

    private GymFacade gymFacade;

    @Operation(
            summary = "Create a training",
            description = "Records a training for the specified trainee and trainer. Either participant can create it.",
            security = @SecurityRequirement(name = "bearerAuth"),
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    description = "All fields are required. Use yyyy-MM-dd for date and a positive integer for duration.",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = RegisterTrainingRequest.class),
                            examples = @ExampleObject(value = "{\"traineeUsername\":\"Paul.McCartney\",\"trainerUsername\":\"Liam.Gallagher\",\"name\":\"Morning yoga\",\"type\":\"yoga\",\"date\":\"2026-12-02\",\"duration\":60}"))))
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Training created.",
                    content = @Content),
            @ApiResponse(responseCode = "400", description = "The request body, training date, or duration is invalid.",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class),
                            examples = @ExampleObject(name = "Invalid training type", value = """
                                    {"type":"about:blank","title":"Bad Request","status":400,
                                     "detail":"Request validation failed",
                                     "errors":[{"field":"type","message":"Training type must not be blank"}]}
                                    """))),
            @ApiResponse(responseCode = "401", description = "Missing or invalid Bearer token.",
                    headers = @Header(name = "WWW-Authenticate", description = "Bearer authentication challenge.",
                            schema = @Schema(type = "string"))),
            @ApiResponse(responseCode = "403", description = "Only a participant can create this training.",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "The trainee, trainer, or training type does not exist.",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "500", description = "An unexpected error occurred.",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class)))
    })
    @PostMapping("/trainings")
    public ResponseEntity<Void> createTraining(
            @Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody RegisterTrainingRequest trainingRequest){

        gymFacade.createTraining(jwt.getSubject(), trainingRequest);

        return ResponseEntity.ok().build();
    }


    @Autowired
    public void setGymFacade(GymFacade gymFacade){
        this.gymFacade = gymFacade;
    }
}
