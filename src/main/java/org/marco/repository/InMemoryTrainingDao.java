package org.marco.repository;

import org.marco.model.Training;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Repository
public class InMemoryTrainingDao implements TrainingDao{
    private Map<Long, Training> trainingMap;

    @Override
    public Training createTraining(Training training) {
        trainingMap.put(training.getId(),training);
        return training;
    }

    @Override
    public Optional<Training> findById(Long id) {
        Training training = trainingMap.get(id);
        if(training == null){
            return Optional.empty();
        }
        return Optional.of(training);
    }

    @Autowired
    public void setTrainingMap(Map<Long, Training> trainingMap){
        this.trainingMap = trainingMap;
    }
}
