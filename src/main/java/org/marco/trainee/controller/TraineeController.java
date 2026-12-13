package org.marco.trainee.controller;

import jakarta.validation.Valid;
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
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;

@RestController
public class TraineeController {

    private GymFacade gymFacade;
    private AuthorizationExtractor authorizationExtractor;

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

    @GetMapping("/trainees/{username}")
    public ResponseEntity<TraineeProfileResponse> getTrainee(
            @RequestHeader(name = "Authorization", defaultValue = "") String authorization,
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

    @PutMapping("/trainees/{username}")
    public ResponseEntity<UpdateTraineeProfileResponse> updateTrainee(
            @RequestHeader(name = "Authorization", defaultValue = "") String authorization,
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

    @DeleteMapping("/trainees/{username}")
    public ResponseEntity<Void> deleteTrainee(
            @RequestHeader(name = "Authorization", defaultValue = "") String authorization,
            @PathVariable("username") String username){

        LoginCredentials credentials = authorizationExtractor.extractAuthorization(authorization);
        gymFacade.deleteTrainee(credentials.username(), credentials.password(), username);
        return new ResponseEntity<>(HttpStatus.OK);
    }

    @GetMapping("/trainees/{username}/available-trainers")
    public ResponseEntity<List<TrainersListResponse>> getAvailableTrainers(
            @RequestHeader(name = "Authorization", defaultValue = "") String authorization,
            @PathVariable("username") String username){

        LoginCredentials credentials = authorizationExtractor.extractAuthorization(authorization);

        List<Trainer> trainers = gymFacade.getAvailableTrainers(credentials.username(), credentials.password(), username);

        List<TrainersListResponse> response = createTrainersListResponse(trainers);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/trainees/{username}/trainers")
    public ResponseEntity<List<TrainersListResponse>> updateTraineesTrainerList(
            @RequestHeader(name = "Authorization", defaultValue = "") String authorization,
            @PathVariable("username") String username,
            @Valid @RequestBody TrainersListRequest trainersListRequest){

        LoginCredentials credentials = authorizationExtractor.extractAuthorization(authorization);

        List<Trainer> trainers  = gymFacade.updateTrainersList(credentials.username(), credentials.password(), username, trainersListRequest.usernames());
        List<TrainersListResponse> response = createTrainersListResponse(trainers);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/trainees/{username}/trainings")
    public ResponseEntity<List<TraineeTrainingsListResponse>> getTrainingsFromTrainee(
            @RequestHeader(name = "Authorization", defaultValue = "") String authorization,
            @PathVariable("username") String username,
            @RequestParam(value = "from",required = false) String from,
            @RequestParam(value = "to",required = false) String to,
            @RequestParam(value = "trainerName", required = false) String trainerName,
            @RequestParam(value = "trainingType", required = false) String trainingType){

        LoginCredentials credentials = authorizationExtractor.extractAuthorization(authorization);
        List<Training> trainings = gymFacade.getTraineesTrainingList(credentials.username(), credentials.password(), username,from,to,trainerName,trainingType);

        List<TraineeTrainingsListResponse> response = createTrainingsListResponse(trainings);

        return  ResponseEntity.ok(response);
    }

    @PatchMapping("/trainees/{username}")
    public ResponseEntity<Void> changeActiveStatus(
            @RequestHeader(name = "Authorization", defaultValue = "") String authorization,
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
