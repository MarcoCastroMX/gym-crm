package org.marco.trainingType.service;

import org.marco.trainingType.model.TrainingType;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.marco.trainingType.repository.TrainingTypeDao;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class TrainingTypeService {
    private static final Logger LOGGER = LogManager.getLogger(TrainingTypeService.class);
    private final List<String> trainingTyperNames = List.of("fitness","yoga","Zumba","stretching","resistance");

    private TrainingTypeDao trainingTypeDao;

    @Transactional
    public void loadTrainingTypes(){
        int added = 0;
        int existing = 0;
        for(String type :trainingTyperNames){
            Optional<TrainingType> trainingType = trainingTypeDao.findTrainingTypeByName(type);
            if(trainingType.isEmpty()){
                trainingTypeDao.createTrainingType(new TrainingType(type));
                added++;
            } else {
                existing++;
            }
        }
        LOGGER.info("Training type initialization completed: added={}, existing={}", added, existing);
    }

    public List<TrainingType> getAllTrainingTypes(){
        return trainingTypeDao.findAllTrainingTypes();
    }

    @Autowired
    public void setTrainingTypeDao(TrainingTypeDao trainingTypeDao){
        this.trainingTypeDao = trainingTypeDao;
    }
}
