package org.marco.repository;

import org.marco.model.Trainee;
import org.marco.model.Trainer;

import java.util.List;
import java.util.Optional;

public interface TrainerDao {
    Trainer createTrainer(Trainer trainer);
    Optional<Trainer> findByUsername(String username);
    List<Trainer> getFreeTrainers(Trainee trainee);
}
