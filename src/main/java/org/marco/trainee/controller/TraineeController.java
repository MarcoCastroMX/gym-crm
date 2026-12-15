package org.marco.trainee.controller;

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
import org.marco.trainee.dto.*;
import org.marco.trainee.model.Trainee;
import org.marco.trainee2trainer.model.Trainee2Trainer;
import org.marco.trainer.dto.TrainersListRequest;
import org.marco.trainer.dto.TrainersListResponse;
import org.marco.trainer.model.Trainer;
import org.marco.training.dto.TraineeTrainingsListResponse;
import org.marco.training.model.Training;
import org.marco.user.dto.ChangeStatusRequest;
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

@Tag(name = "Trainees", description = "Register and manage trainee profiles, trainer assignments, and training history.")
@RestController
public class TraineeController {

    private GymFacade gymFacade;
    private AuthorizationExtractor authorizationExtractor;

    @Operation(
            summary = "Register a trainee",
            description = "Creates a trainee account with generated credentials. The Location header identifies the new profile.",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    description = "First and last names are required. Date of birth (yyyy-MM-dd) and address are optional.",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = RegisterTraineeRequest.class),
                            examples = @ExampleObject(value = "{\"firstName\":\"Paul\",\"lastName\":\"McCartney\",\"dateOfBirth\":\"1998-04-12\",\"address\":\"100 Example Avenue\"}"))))
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Account created.",
                    headers = @Header(name = "Location", description = "URI of the new profile.",
                            schema = @Schema(type = "string", format = "uri")),
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = UserProfileResponse.class))),
            @ApiResponse(responseCode = "400", description = "The names are missing or the date of birth is invalid.",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "500", description = "An unexpected error occurred.",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class)))
    })
    @PostMapping("/trainees")
    public ResponseEntity<UserProfileResponse> registerTrainee(@Valid @RequestBody RegisterTraineeRequest newTrainee){
        Trainee created = gymFacade.createTrainee(newTrainee.firstName(),newTrainee.lastName(),newTrainee.dateOfBirth(), newTrainee.address());
        UserProfileResponse response = new UserProfileResponse(created.getUser().getUsername(),created.getUser().getPassword());

        URI uri = ServletUriComponentsBuilder.fromCurrentRequestUri()
                .pathSegment("{username}")
                .encode()
                .buildAndExpand(response.username())
                .toUri();

        return ResponseEntity.created(uri).body(response);
    }

    @Operation(
            summary = "Get a trainee profile",
            description = "Returns the trainee's profile and assigned trainers.",
            security = @SecurityRequirement(name = "basicAuth"))
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Trainee profile retrieved.",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = TraineeProfileResponse.class))),
            @ApiResponse(responseCode = "400", description = "The username is blank.",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "401", description = "Missing or invalid credentials.",
                    headers = @Header(name = "WWW-Authenticate", description = "HTTP Basic authentication challenge.",
                            schema = @Schema(type = "string")),
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "The trainee does not exist.",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "500", description = "An unexpected error occurred.",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class)))
    })
    @GetMapping("/trainees/{username}")
    public ResponseEntity<TraineeProfileResponse> getTrainee(
            @Parameter(hidden = true)
            @RequestHeader(name = "Authorization", defaultValue = "") String authorization,
            @Parameter(description = "Username of the trainee.", required = true, example = "Paul.McCartney")
            @PathVariable("username") String username){

        LoginCredentials credentials = authorizationExtractor.extractAuthorization(authorization);

        TraineeAndRelationsDTO dto = gymFacade.getTraineeProfile(credentials.username(), credentials.password(),username);

        List<Trainer> trainers = new ArrayList<>();
        for(Trainee2Trainer trainee2Trainer : dto.relations()){
            trainers.add(trainee2Trainer.getTrainer());
        }
        List<TrainersListResponse> trainersListResponses =  createTrainersListResponse(trainers);

        TraineeProfileResponse response =new TraineeProfileResponse(dto.trainee().getUser().getFirstName(),dto.trainee().getUser().getLastName(),dto.trainee().getDateOfBirth(),dto.trainee().getAddress(),dto.trainee().getUser().isActive(),trainersListResponses);
        return ResponseEntity.ok(response);
    }

    @Operation(
            summary = "Update a trainee profile",
            description = "Updates the trainee's profile and returns the updated details with the assigned trainers.",
            security = @SecurityRequirement(name = "basicAuth"),
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    description = "First name, last name, and isActive are required. Date of birth (yyyy-MM-dd) and address are optional.",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = UpdateTraineeRequest.class),
                            examples = @ExampleObject(value = "{\"firstName\":\"Paul\",\"lastName\":\"McCartney\",\"isActive\":true}"))))
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Updated trainee profile returned.",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = UpdateTraineeProfileResponse.class))),
            @ApiResponse(responseCode = "400", description = "The request body or a profile field is invalid.",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "401", description = "Missing or invalid credentials.",
                    headers = @Header(name = "WWW-Authenticate", description = "HTTP Basic authentication challenge.",
                            schema = @Schema(type = "string")),
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "The trainee does not exist.",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "500", description = "An unexpected error occurred.",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class)))
    })
    @PutMapping("/trainees/{username}")
    public ResponseEntity<UpdateTraineeProfileResponse> updateTrainee(
            @Parameter(hidden = true)
            @RequestHeader(name = "Authorization", defaultValue = "") String authorization,
            @Parameter(description = "Username of the trainee.", required = true, example = "Paul.McCartney")
            @PathVariable("username") String username,
            @Valid @RequestBody UpdateTraineeRequest traineeRequest){

        LoginCredentials credentials = authorizationExtractor.extractAuthorization(authorization);

        TraineeAndRelationsDTO dto = gymFacade.updateTraineeProfile(credentials.username(), credentials.password(), username,traineeRequest);

        List<Trainer> trainers = new ArrayList<>();
        for(Trainee2Trainer trainee2Trainer : dto.relations()){
            trainers.add(trainee2Trainer.getTrainer());
        }

        List<TrainersListResponse> trainersListResponses =  createTrainersListResponse(trainers);

        UpdateTraineeProfileResponse response =new UpdateTraineeProfileResponse(dto.trainee().getUser().getUsername(),dto.trainee().getUser().getFirstName(),dto.trainee().getUser().getLastName(),dto.trainee().getDateOfBirth(),dto.trainee().getAddress(),dto.trainee().getUser().isActive(),trainersListResponses);
        return ResponseEntity.ok(response);
    }

    @Operation(
            summary = "Delete a trainee profile",
            description = "Permanently deletes the trainee account, its training records, and its trainer assignments.",
            security = @SecurityRequirement(name = "basicAuth"))
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Trainee deleted.",
                    content = @Content),
            @ApiResponse(responseCode = "401", description = "Missing or invalid credentials.",
                    headers = @Header(name = "WWW-Authenticate", description = "HTTP Basic authentication challenge.",
                            schema = @Schema(type = "string")),
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "The trainee does not exist.",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "500", description = "An unexpected error occurred.",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class)))
    })
    @DeleteMapping("/trainees/{username}")
    public ResponseEntity<Void> deleteTrainee(
            @Parameter(hidden = true)
            @RequestHeader(name = "Authorization", defaultValue = "") String authorization,
            @Parameter(description = "Username of the trainee.", required = true, example = "Paul.McCartney")
            @PathVariable("username") String username){

        LoginCredentials credentials = authorizationExtractor.extractAuthorization(authorization);
        gymFacade.deleteTrainee(credentials.username(), credentials.password(), username);
        return new ResponseEntity<>(HttpStatus.OK);
    }

    @Operation(
            summary = "List available trainers for a trainee",
            description = "Returns active trainers who are not assigned to the trainee.",
            security = @SecurityRequirement(name = "basicAuth"))
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Available trainers retrieved.",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            array = @ArraySchema(schema = @Schema(implementation = TrainersListResponse.class)))),
            @ApiResponse(responseCode = "401", description = "Missing or invalid credentials.",
                    headers = @Header(name = "WWW-Authenticate", description = "HTTP Basic authentication challenge.",
                            schema = @Schema(type = "string")),
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "The trainee does not exist.",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "500", description = "An unexpected error occurred.",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class)))
    })
    @GetMapping("/trainees/{username}/available-trainers")
    public ResponseEntity<List<TrainersListResponse>> getAvailableTrainers(
            @Parameter(hidden = true)
            @RequestHeader(name = "Authorization", defaultValue = "") String authorization,
            @Parameter(description = "Username of the trainee.", required = true, example = "Paul.McCartney")
            @PathVariable("username") String username){

        LoginCredentials credentials = authorizationExtractor.extractAuthorization(authorization);

        List<Trainer> trainers = gymFacade.getAvailableTrainers(credentials.username(), credentials.password(), username);

        List<TrainersListResponse> response = createTrainersListResponse(trainers);
        return ResponseEntity.ok(response);
    }

    @Operation(
            summary = "Replace a trainee's trainer assignments",
            description = "Replaces the assigned trainers with the supplied list. Send an empty usernames array to clear all assignments.",
            security = @SecurityRequirement(name = "basicAuth"),
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    description = "The usernames array is required. Each username must be nonblank.",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = TrainersListRequest.class),
                            examples = @ExampleObject(value = "{\"usernames\":[\"Liam.Gallagher\"]}"))))
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Updated trainer assignments returned.",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            array = @ArraySchema(schema = @Schema(implementation = TrainersListResponse.class)))),
            @ApiResponse(responseCode = "400", description = "The usernames list is missing or contains an invalid value.",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "401", description = "Missing or invalid credentials.",
                    headers = @Header(name = "WWW-Authenticate", description = "HTTP Basic authentication challenge.",
                            schema = @Schema(type = "string")),
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "The trainee or a requested trainer does not exist.",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "409", description = "A requested trainer is inactive.",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "500", description = "An unexpected error occurred.",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class)))
    })
    @PutMapping("/trainees/{username}/trainers")
    public ResponseEntity<List<TrainersListResponse>> updateTraineesTrainerList(
            @Parameter(hidden = true)
            @RequestHeader(name = "Authorization", defaultValue = "") String authorization,
            @Parameter(description = "Username of the trainee.", required = true, example = "Paul.McCartney")
            @PathVariable("username") String username,
            @Valid @RequestBody TrainersListRequest trainersListRequest){

        LoginCredentials credentials = authorizationExtractor.extractAuthorization(authorization);

        List<Trainer> trainers  = gymFacade.updateTrainersList(credentials.username(), credentials.password(), username, trainersListRequest.usernames());
        List<TrainersListResponse> response = createTrainersListResponse(trainers);
        return ResponseEntity.ok(response);
    }

    @Operation(
            summary = "List a trainee's trainings",
            description = "Returns trainings that match the optional date range, trainer name, and training type filters.",
            security = @SecurityRequirement(name = "basicAuth"))
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Trainee trainings retrieved.",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            array = @ArraySchema(schema = @Schema(implementation = TraineeTrainingsListResponse.class)))),
            @ApiResponse(responseCode = "400", description = "A date filter is invalid or the start date follows the end date.",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "401", description = "Missing or invalid credentials.",
                    headers = @Header(name = "WWW-Authenticate", description = "HTTP Basic authentication challenge.",
                            schema = @Schema(type = "string")),
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "The trainee or the requested training type does not exist.",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "500", description = "An unexpected error occurred.",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class)))
    })
    @GetMapping("/trainees/{username}/trainings")
    public ResponseEntity<List<TraineeTrainingsListResponse>> getTrainingsFromTrainee(
            @Parameter(hidden = true)
            @RequestHeader(name = "Authorization", defaultValue = "") String authorization,
            @Parameter(description = "Username of the trainee.", required = true, example = "Paul.McCartney")
            @PathVariable("username") String username,
            @Parameter(description = "Start date (inclusive).", example = "2026-12-01", schema = @Schema(type = "string", format = "date"))
            @RequestParam(value = "from",required = false) String from,
            @Parameter(description = "End date (inclusive).", example = "2026-12-31", schema = @Schema(type = "string", format = "date"))
            @RequestParam(value = "to",required = false) String to,
            @Parameter(description = "Filter by trainer name.", example = "Liam Gallagher")
            @RequestParam(value = "trainerName", required = false) String trainerName,
            @Parameter(description = "Filter by training type name.", example = "Yoga")
            @RequestParam(value = "trainingType", required = false) String trainingType){

        LoginCredentials credentials = authorizationExtractor.extractAuthorization(authorization);
        List<Training> trainings = gymFacade.getTraineesTrainingList(credentials.username(), credentials.password(), username,from,to,trainerName,trainingType);

        List<TraineeTrainingsListResponse> response = createTrainingsListResponse(trainings);

        return  ResponseEntity.ok(response);
    }

    @Operation(
            summary = "Set a trainee's active status",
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
            @ApiResponse(responseCode = "404", description = "The trainee does not exist.",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "500", description = "An unexpected error occurred.",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class)))
    })
    @PatchMapping("/trainees/{username}")
    public ResponseEntity<Void> changeActiveStatus(
            @Parameter(hidden = true)
            @RequestHeader(name = "Authorization", defaultValue = "") String authorization,
            @Parameter(description = "Username of the trainee.", required = true, example = "Paul.McCartney")
            @PathVariable("username") String username,
            @Valid @RequestBody ChangeStatusRequest request){

        LoginCredentials credentials = authorizationExtractor.extractAuthorization(authorization);
        gymFacade.changeActiveStatusOfTrainee(credentials.username(), credentials.password(),username,request.isActive());

        return new ResponseEntity<>(HttpStatus.OK);
    }

    private List<TrainersListResponse> createTrainersListResponse(List<Trainer> relations){
        List<TrainersListResponse> trainersListResponses = new ArrayList<>();
        for(Trainer trainer : relations){
            trainersListResponses.add(new TrainersListResponse(trainer.getUser().getUsername(),trainer.getUser().getFirstName(),trainer.getUser().getLastName(),trainer.getSpecialization()));
        }
        return  trainersListResponses;
    }

    private List<TraineeTrainingsListResponse> createTrainingsListResponse(List<Training> trainings){
        List<TraineeTrainingsListResponse> trainingsListResponses = new ArrayList<>();
        for(Training training : trainings){
            trainingsListResponses.add(new TraineeTrainingsListResponse(training.getName(),training.getDate(),training.getType(),training.getDuration(),training.getTrainer().getUser().getFirstName() + " " + training.getTrainer().getUser().getLastName()));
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
