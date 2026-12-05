package org.marco.service;

import org.marco.model.TrainingType;
import org.marco.repository.TrainingTypeDao;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class TrainingTypeService {
    private final List<String> trainingTyperNames = List.of("fitness","yoga","Zumba","stretching","resistance");

    private TrainingTypeDao trainingTypeDao;

    @Transactional
    public void loadTrainingTypes(){
        for(String type :trainingTyperNames){
            Optional<TrainingType> trainingType = trainingTypeDao.findTrainingTypeByName(type);
            if(trainingType.isEmpty()){
                trainingTypeDao.createTrainingType(new TrainingType(type));
            }
        }
    }

    @Autowired
    public void setTrainingTypeDao(TrainingTypeDao trainingTypeDao){
        this.trainingTypeDao = trainingTypeDao;
    }
}
