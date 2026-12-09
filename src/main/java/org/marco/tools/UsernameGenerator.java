package org.marco.tools;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.marco.trainee.repository.TraineeDao;
import org.marco.trainer.repository.TrainerDao;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class UsernameGenerator {
    private TrainerDao trainerDao;
    private TraineeDao traineeDao;
    private static final Logger LOGGER = LogManager.getLogger();

    public String generateValidUsername(String firstName, String lastName){
        int suffix = 1;
        String username = firstName + "." + lastName;
        StringBuilder temporalUsername = new StringBuilder(username);
        while(true){
            if(traineeDao.findByUsername(temporalUsername.toString()).isEmpty() && trainerDao.findByUsername(temporalUsername.toString()).isEmpty()){
                return temporalUsername.toString();
            }
            LOGGER.debug("Username collision; generation attempt {}", suffix);
            temporalUsername = new StringBuilder(username);
            temporalUsername.append(suffix);
            suffix++;
        }
    }

    @Autowired
    public void setTrainerDao(TrainerDao trainerDao) {
        this.trainerDao = trainerDao;
    }

    @Autowired
    public void setTraineeDao(TraineeDao traineeDao) {
        this.traineeDao = traineeDao;
    }
}
