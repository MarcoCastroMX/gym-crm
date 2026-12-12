package org.marco.trainingType.controller;

import org.marco.GymFacade;
import org.marco.auth.AuthorizationExtractor;
import org.marco.trainingType.model.TrainingType;
import org.marco.user.dto.LoginCredentials;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class TrainingTypeController {

    private GymFacade gymFacade;
    private AuthorizationExtractor authorizationExtractor;

    @GetMapping("/types")
    public ResponseEntity<List<TrainingType>> getTrainingTypes(@RequestHeader(name = "Authorization", defaultValue = "") String authorization){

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
