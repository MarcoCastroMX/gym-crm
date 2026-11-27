package org.marco.repository;

import org.marco.model.Training;
import org.springframework.stereotype.Repository;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Repository
public class InMemoryTrainingDao implements TrainingDao{
    Map<Long, Training> trainingMap = new HashMap<>();

    @Override
    public Training createTraining(Training training) {
        trainingMap.put(training.getId(),training);
        return training;
    }

    @Override
    public Optional<Training> findById(Long id) {
        return Optional.of(trainingMap.get(id));
    }
}
