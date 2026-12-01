package org.marco.repository;

import org.marco.model.Trainee;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.Map;
import java.util.Optional;

@Repository
public class InMemoryTraineeDao implements TraineeDao{
    private Map<String, Trainee> traineeMap;

    @Override
    public Trainee createTrainee(Trainee trainee) {
        traineeMap.put(trainee.getUsername(),trainee);
        return trainee;
    }

    @Override
    public Optional<Trainee> findByUsername(String username) {
        Trainee trainee = traineeMap.get(username);
        if(trainee == null){
            return Optional.empty();
        }
        return Optional.of(trainee);
    }

    @Override
    public Trainee updateTrainee(String username, Trainee trainee) {
        traineeMap.put(username,trainee);
        return trainee;
    }

    @Override
    public long deleteTrainee(String username) {
        long id = traineeMap.get(username).getId();
        traineeMap.remove(username);
        return id;
    }

    @Autowired
    public void setTraineeMap(Map<String, Trainee> traineeMap){
        this.traineeMap = traineeMap;
    }
}
