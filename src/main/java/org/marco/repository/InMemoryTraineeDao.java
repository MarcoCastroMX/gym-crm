package org.marco.repository;

import org.marco.model.Trainee;
import org.springframework.stereotype.Repository;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Repository
public class InMemoryTraineeDao implements TraineeDao{
    Map<String, Trainee> traineeMap = new HashMap<>();

    @Override
    public Trainee createTrainee(Trainee trainee) {
        traineeMap.put(trainee.getUsername(),trainee);
        return trainee;
    }

    @Override
    public Optional<Trainee> findByUsername(String username) {
        return Optional.of(traineeMap.get(username));
    }

    @Override
    public Trainee updateTrainee(String username, Trainee trainee) {
        traineeMap.put(username,trainee);
        return trainee;
    }

    @Override
    public void deleteTrainee(String username) {
        traineeMap.remove(username);
    }
}
