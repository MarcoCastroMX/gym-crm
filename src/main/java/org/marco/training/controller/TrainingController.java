package org.marco.training.controller;

import jakarta.validation.Valid;
import org.marco.GymFacade;
import org.marco.auth.AuthorizationExtractor;
import org.marco.training.dto.RegisterTrainingRequest;
import org.marco.training.model.Training;
import org.marco.user.dto.LoginCredentials;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TrainingController {

    private GymFacade gymFacade;
    private AuthorizationExtractor authorizationExtractor;

    @PostMapping("/trainings")
    public ResponseEntity<Void> createTraining(
            @RequestHeader(name = "Authorization", defaultValue = "") String authorization,
            @Valid @RequestBody RegisterTrainingRequest trainingRequest){

        LoginCredentials credentials = authorizationExtractor.extractAuthorization(authorization);
        Training training = gymFacade.createTraining(credentials.username(), credentials.password(), trainingRequest);

        return new ResponseEntity<>(HttpStatus.OK);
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
