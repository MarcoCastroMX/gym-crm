package org.marco.repository;

import org.marco.model.Trainee;

import java.util.Optional;

public interface TraineeDao {
    Trainee createTrainee(Trainee trainee);
    Optional<Trainee> findByUsername(String username);
    Trainee updateTrainee(String username, Trainee trainee);
    long deleteTrainee(String username);
}
