package org.marco.trainee.controller;

import jakarta.validation.Valid;
import org.marco.GymFacade;
import org.marco.trainee.dto.RegisterTraineeRequest;
import org.marco.trainee.model.Trainee;
import org.marco.user.dto.UserProfileResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

@RestController
public class TraineeController {

    private GymFacade gymFacade;

    @PostMapping("/trainees")
    public ResponseEntity<UserProfileResponse> registerTrainee(@Valid @RequestBody RegisterTraineeRequest newTrainee){
        Trainee created = gymFacade.createTrainee(newTrainee.firstName(),newTrainee.lastName(),newTrainee.dateOfBirth(), newTrainee.address());
        UserProfileResponse response = new UserProfileResponse(created.getUser().getUsername(),created.getUser().getPassword());

        URI uri = URI.create("trainee/"+created.getId());

        return ResponseEntity.created(uri).body(response);
    }




    @Autowired
    public void setGymFacade(GymFacade gymFacade){
        this.gymFacade = gymFacade;
    }
}
