package org.marco.trainer.controller;

import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.headers.Header;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.marco.GymFacade;
import org.marco.auth.AuthorizationExtractor;
import org.marco.trainee.dto.TraineesListResponse;
import org.marco.trainee.model.Trainee;
import org.marco.trainee2trainer.model.Trainee2Trainer;
import org.marco.trainer.dto.*;
import org.marco.trainer.model.Trainer;
import org.marco.training.dto.TrainerTrainingListResponse;
import org.marco.training.model.Training;
import org.marco.user.dto.ChangeStatusRequest;
import org.marco.user.dto.CreatedUser;
import org.marco.user.dto.LoginCredentials;
import org.marco.user.dto.UserProfileResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;

@Tag(name = "Trainers", description = "Register and manage trainer profiles and view their training history.")
@RestController
public class TrainerController {

    private GymFacade gymFacade;
    private AuthorizationExtractor authorizationExtractor;

    @Operation(
            summary = "Register a trainer",
            description = "Creates a trainer account with generated credentials. The Location header identifies the new profile.",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    description = "A first name, last name, and specialization from the training type catalog are required.",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = RegisterTrainerRequest.class),
                            examples = @ExampleObject(value = "{\"firstName\":\"Liam\",\"lastName\":\"Gallagher\",\"specialization\":\"Yoga\"}"))))
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Account created.",
                    headers = @Header(name = "Location", description = "URI of the new profile.",
                            schema = @Schema(type = "string", format = "uri")),
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = UserProfileResponse.class))),
            @ApiResponse(responseCode = "400", description = "A required registration field is missing or invalid.",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "The requested specialization does not exist.",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "500", description = "An unexpected error occurred.",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class)))
    })
    @PostMapping("/trainers")
    public ResponseEntity<UserProfileResponse> registerTrainer(@Valid @RequestBody RegisterTrainerRequest newTrainer){
        CreatedUser created = gymFacade.createTrainer(newTrainer.firstName(),newTrainer.lastName(),newTrainer.specialization());
        UserProfileResponse response = new UserProfileResponse(created.user().getUsername(),created.rawPassword());

        URI uri = ServletUriComponentsBuilder.fromCurrentRequestUri()
                .pathSegment("{username}")
                .encode()
                .buildAndExpand(response.username())
                .toUri();

        return ResponseEntity.created(uri).body(response);
    }

    @Operation(
            summary = "Get a trainer profile",
            description = "Returns the trainer's profile, specialization, and assigned trainees.",
            security = @SecurityRequirement(name = "basicAuth"))
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Trainer profile retrieved.",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = TrainerProfileResponse.class))),
            @ApiResponse(responseCode = "400", description = "The username is blank.",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "401", description = "Missing or invalid credentials.",
                    headers = @Header(name = "WWW-Authenticate", description = "HTTP Basic authentication challenge.",
                            schema = @Schema(type = "string")),
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "The trainer does not exist.",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "500", description = "An unexpected error occurred.",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class)))
    })
    @GetMapping("/trainers/{username}")
    public ResponseEntity<TrainerProfileResponse> getTrainer(
            @Parameter(hidden = true)
            @RequestHeader(name = "Authorization", defaultValue = "") String authorization,
            @Parameter(description = "Username of the trainer.", required = true, example = "Liam.Gallagher")
            @PathVariable("username") String username){

        LoginCredentials credentials = authorizationExtractor.extractAuthorization(authorization);

        TrainerAndRelationsDTO dto = gymFacade.getTrainerProfile(credentials.username(), credentials.password(),username);

        List<TraineesListResponse> traineesListResponses =  createTraineesListResponse(dto.relations());

        TrainerProfileResponse response =new TrainerProfileResponse(dto.trainer().getUser().getFirstName(),dto.trainer().getUser().getLastName(),dto.trainer().getSpecialization(),dto.trainer().getUser().isActive(),traineesListResponses);
        return ResponseEntity.ok(response);
    }

    @Operation(
            summary = "Update a trainer profile",
            description = "Updates the trainer's name and active status. Specialization is read-only and retains its existing value.",
            security = @SecurityRequirement(name = "basicAuth"),
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    description = "First name, last name, and isActive are required. Omit specialization because this operation does not change it.",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = UpdateTrainerRequest.class),
                            examples = @ExampleObject(value = "{\"firstName\":\"Liam\",\"lastName\":\"Gallagher\",\"isActive\":true}"))))
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Updated trainer profile returned.",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = UpdateTrainerProfileResponse.class))),
            @ApiResponse(responseCode = "400", description = "The request body or a profile field is invalid.",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "401", description = "Missing or invalid credentials.",
                    headers = @Header(name = "WWW-Authenticate", description = "HTTP Basic authentication challenge.",
                            schema = @Schema(type = "string")),
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "The trainer does not exist.",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "500", description = "An unexpected error occurred.",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class)))
    })
    @PutMapping("/trainers/{username}")
    public ResponseEntity<UpdateTrainerProfileResponse> updateTrainer(
            @Parameter(hidden = true)
            @RequestHeader(name = "Authorization", defaultValue = "") String authorization,
            @Parameter(description = "Username of the trainer.", required = true, example = "Liam.Gallagher")
            @PathVariable("username") String username,
            @Valid @RequestBody UpdateTrainerRequest trainerRequest){

        LoginCredentials credentials = authorizationExtractor.extractAuthorization(authorization);

        TrainerAndRelationsDTO dto = gymFacade.updateTrainerProfile(credentials.username(), credentials.password(),username,trainerRequest);

        List<TraineesListResponse> traineesListResponses =  createTraineesListResponse(dto.relations());

        UpdateTrainerProfileResponse response =new UpdateTrainerProfileResponse(dto.trainer().getUser().getUsername(),dto.trainer().getUser().getFirstName(),dto.trainer().getUser().getLastName(),dto.trainer().getSpecialization(),dto.trainer().getUser().isActive(),traineesListResponses);
        return ResponseEntity.ok(response);
    }

    @Operation(
            summary = "List a trainer's trainings",
            description = "Returns trainings that match the optional date range and trainee name filters.",
            security = @SecurityRequirement(name = "basicAuth"))
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Trainer trainings retrieved.",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            array = @ArraySchema(schema = @Schema(implementation = TrainerTrainingListResponse.class)))),
            @ApiResponse(responseCode = "400", description = "A date filter is invalid or the start date follows the end date.",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "401", description = "Missing or invalid credentials.",
                    headers = @Header(name = "WWW-Authenticate", description = "HTTP Basic authentication challenge.",
                            schema = @Schema(type = "string")),
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "The trainer does not exist.",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "500", description = "An unexpected error occurred.",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class)))
    })
    @GetMapping("/trainers/{username}/trainings")
    public ResponseEntity<List<TrainerTrainingListResponse>> getTrainingFromTrainee(
            @Parameter(hidden = true)
            @RequestHeader(name = "Authorization", defaultValue = "") String authorization,
            @Parameter(description = "Username of the trainer.", required = true, example = "Liam.Gallagher")
            @PathVariable("username") String username,
            @Parameter(description = "Start date (inclusive).", example = "2026-12-01", schema = @Schema(type = "string", format = "date"))
            @RequestParam(value = "from",required = false) String from,
            @Parameter(description = "End date (inclusive).", example = "2026-12-31", schema = @Schema(type = "string", format = "date"))
            @RequestParam(value = "to",required = false) String to,
            @Parameter(description = "Filter by trainee name.", example = "Paul McCartney")
            @RequestParam(value = "traineeName", required = false) String traineeName){

        LoginCredentials credentials = authorizationExtractor.extractAuthorization(authorization);
        List<Training> trainings = gymFacade.getTrainersTrainingList(credentials.username(), credentials.password(),username,from,to,traineeName);

        List<TrainerTrainingListResponse> response = createTrainingsListResponse(trainings);

        return  ResponseEntity.ok(response);
    }

    @Operation(
            summary = "Set a trainer's active status",
            description = "Sets the active status to the supplied value. Repeating the same request leaves the status unchanged.",
            security = @SecurityRequirement(name = "basicAuth"),
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    description = "The isActive boolean is required.",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ChangeStatusRequest.class),
                            examples = @ExampleObject(value = "{\"isActive\":false}"))))
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Active status set.",
                    content = @Content),
            @ApiResponse(responseCode = "400", description = "The request body or active status is invalid.",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "401", description = "Missing or invalid credentials.",
                    headers = @Header(name = "WWW-Authenticate", description = "HTTP Basic authentication challenge.",
                            schema = @Schema(type = "string")),
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "The trainer does not exist.",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "500", description = "An unexpected error occurred.",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class)))
    })
    @PatchMapping("/trainers/{username}")
    public ResponseEntity<Void> changeActiveStatus(
            @Parameter(hidden = true)
            @RequestHeader(name = "Authorization", defaultValue = "") String authorization,
            @Parameter(description = "Username of the trainer.", required = true, example = "Liam.Gallagher")
            @PathVariable("username") String username,
            @Valid @RequestBody ChangeStatusRequest request){

        LoginCredentials credentials = authorizationExtractor.extractAuthorization(authorization);
        gymFacade.changeActiveStatusOfTrainer(credentials.username(), credentials.password(),username,request.isActive());

        return new ResponseEntity<>(HttpStatus.OK);
    }

    private List<TraineesListResponse> createTraineesListResponse(List<Trainee2Trainer> relations){
        List<TraineesListResponse> traineesListResponses = new ArrayList<>();
        for(Trainee2Trainer trainee2Trainer : relations){
            Trainee trainee = trainee2Trainer.getTrainee();
            traineesListResponses.add(new TraineesListResponse(trainee.getUser().getUsername(),trainee.getUser().getFirstName(),trainee.getUser().getLastName()));
        }
        return  traineesListResponses;
    }

    private List<TrainerTrainingListResponse> createTrainingsListResponse(List<Training> trainings){
        List<TrainerTrainingListResponse> trainingsListResponses = new ArrayList<>();
        for(Training training : trainings){
            trainingsListResponses.add(new TrainerTrainingListResponse(training.getName(),training.getDate(),training.getType(),training.getDuration(),training.getTrainee().getUser().getFirstName() + " " + training.getTrainee().getUser().getLastName()));
        }
        return  trainingsListResponses;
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
