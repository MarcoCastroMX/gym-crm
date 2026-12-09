package org.marco.trainee.repository;

import org.marco.trainee.model.Trainee;

import java.util.Optional;

public interface TraineeDao {
    Trainee createTrainee(Trainee trainee);
    Optional<Trainee> findByUsername(String username);
    long deleteTrainee(Trainee trainee);
}
