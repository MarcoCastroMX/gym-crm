package org.marco.config;

import org.marco.trainingType.service.TrainingTypeService;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
public class GymDataInitializer implements ApplicationRunner {

    private final TrainingTypeService trainingTypeService;

    public GymDataInitializer(TrainingTypeService trainingTypeService) {
        this.trainingTypeService = trainingTypeService;
    }

    @Override
    public void run(ApplicationArguments args) {
        trainingTypeService.loadTrainingTypes();
    }
}
