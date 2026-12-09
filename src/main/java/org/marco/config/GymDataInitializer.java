package org.marco.config;

import jakarta.annotation.PostConstruct;
import org.marco.trainingType.service.TrainingTypeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class GymDataInitializer {

    private TrainingTypeService trainingTypeService;

    @PostConstruct
    public void init(){
        trainingTypeService.loadTrainingTypes();
    }

    @Autowired
    public void setTrainingTypeService(TrainingTypeService trainingTypeService){
        this.trainingTypeService = trainingTypeService;
    }
}

