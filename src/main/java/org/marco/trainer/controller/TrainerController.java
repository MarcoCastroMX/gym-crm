package org.marco.trainer.controller;

import jakarta.validation.Valid;
import org.marco.GymFacade;
import org.marco.auth.AuthorizationExtractor;
import org.marco.trainee.dto.TraineeAndRelationsDTO;
import org.marco.trainee.dto.TraineesListResponse;
import org.marco.trainee.dto.UpdateTraineeProfileResponse;
import org.marco.trainee.dto.UpdateTraineeRequest;
import org.marco.trainee.model.Trainee;
import org.marco.trainee2trainer.model.Trainee2Trainer;
import org.marco.trainer.dto.*;
import org.marco.trainer.model.Trainer;
import org.marco.user.dto.LoginCredentials;
import org.marco.user.dto.UserProfileResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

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

        URI uri = URI.create("trainer/"+created.getId());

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

    private List<TraineesListResponse> createTraineesListResponse(List<Trainee2Trainer> relations){
        List<TraineesListResponse> traineesListResponses = new ArrayList<>();
        for(Trainee2Trainer trainee2Trainer : relations){
            Trainee trainee = trainee2Trainer.getTrainee();
            traineesListResponses.add(new TraineesListResponse(trainee.getUser().getUsername(),trainee.getUser().getFirstName(),trainee.getUser().getLastName()));
        }
        return  traineesListResponses;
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
