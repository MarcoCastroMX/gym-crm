package org.marco.trainer.controller;

import jakarta.validation.Valid;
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
public class TrainerController {

    private GymFacade gymFacade;
    private AuthorizationExtractor authorizationExtractor;

    @PostMapping("/trainers")
    public ResponseEntity<UserProfileResponse> registerTrainer(@Valid @RequestBody RegisterTrainerRequest newTrainer){
        Trainer created = gymFacade.createTrainer(newTrainer.firstName(),newTrainer.lastName(),newTrainer.specialization());
        UserProfileResponse response = new UserProfileResponse(created.getUser().getUsername(),created.getUser().getPassword());

        URI uri = ServletUriComponentsBuilder.fromCurrentRequestUri()
                .pathSegment("{username}")
                .encode()
                .buildAndExpand(response.username())
                .toUri();

        return ResponseEntity.created(uri).body(response);
    }

    @GetMapping("/trainers/{username}")
    public ResponseEntity<TrainerProfileResponse> getTrainer(
            @RequestHeader(name = "Authorization", defaultValue = "") String authorization,
            @PathVariable("username") String username){

        LoginCredentials credentials = authorizationExtractor.extractAuthorization(authorization);

        TrainerAndRelationsDTO dto = gymFacade.getTrainerProfile(credentials.username(), credentials.password(),username);

        List<TraineesListResponse> traineesListResponses =  createTraineesListResponse(dto.relations());

        TrainerProfileResponse response =new TrainerProfileResponse(dto.trainer().getUser().getFirstName(),dto.trainer().getUser().getLastName(),dto.trainer().getSpecialization(),dto.trainer().getUser().isActive(),traineesListResponses);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/trainers/{username}")
    public ResponseEntity<UpdateTrainerProfileResponse> updateTrainer(
            @RequestHeader(name = "Authorization", defaultValue = "") String authorization,
            @PathVariable("username") String username,
            @Valid @RequestBody UpdateTrainerRequest trainerRequest){

        LoginCredentials credentials = authorizationExtractor.extractAuthorization(authorization);

        TrainerAndRelationsDTO dto = gymFacade.updateTrainerProfile(credentials.username(), credentials.password(),username,trainerRequest);

        List<TraineesListResponse> traineesListResponses =  createTraineesListResponse(dto.relations());

        UpdateTrainerProfileResponse response =new UpdateTrainerProfileResponse(dto.trainer().getUser().getUsername(),dto.trainer().getUser().getFirstName(),dto.trainer().getUser().getLastName(),dto.trainer().getSpecialization(),dto.trainer().getUser().isActive(),traineesListResponses);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/trainers/{username}/trainings")
    public ResponseEntity<List<TrainerTrainingListResponse>> getTrainingFromTrainee(
            @RequestHeader(name = "Authorization", defaultValue = "") String authorization,
            @PathVariable("username") String username,
            @RequestParam(value = "from",required = false) String from,
            @RequestParam(value = "to",required = false) String to,
            @RequestParam(value = "traineeName", required = false) String traineeName){

        LoginCredentials credentials = authorizationExtractor.extractAuthorization(authorization);
        List<Training> trainings = gymFacade.getTrainersTrainingList(credentials.username(), credentials.password(),username,from,to,traineeName);

        List<TrainerTrainingListResponse> response = createTrainingsListResponse(trainings);

        return  ResponseEntity.ok(response);
    }

    @PatchMapping("/trainers/{username}")
    public ResponseEntity<Void> changeActiveStatus(
            @RequestHeader(name = "Authorization", defaultValue = "") String authorization,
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
