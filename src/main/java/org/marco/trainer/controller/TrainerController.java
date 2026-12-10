package org.marco.trainer.controller;

import jakarta.validation.Valid;
import org.marco.GymFacade;
import org.marco.trainer.dto.RegisterTrainerRequest;
import org.marco.trainer.model.Trainer;
import org.marco.user.dto.UserProfileResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

@RestController
public class TrainerController {

    private GymFacade gymFacade;

    @PostMapping("/trainers")
    public ResponseEntity<UserProfileResponse> registerTrainer(@Valid @RequestBody RegisterTrainerRequest newTrainer){
        Trainer created = gymFacade.createTrainer(newTrainer.firstName(),newTrainer.lastName(),newTrainer.specialization());
        UserProfileResponse response = new UserProfileResponse(created.getUser().getUsername(),created.getUser().getPassword());

        URI uri = URI.create("trainer/"+created.getId());

        return ResponseEntity.created(uri).body(response);
    }

    @Autowired
    public void setGymFacade(GymFacade gymFacade){
        this.gymFacade = gymFacade;
    }
}
