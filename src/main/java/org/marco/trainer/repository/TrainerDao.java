package org.marco.trainer.repository;

import org.marco.trainer.model.Trainer;

import java.util.List;
import java.util.Optional;

public interface TrainerDao {
    Trainer createTrainer(Trainer trainer);
    Optional<Trainer> findByUsername(String username);
    List<Trainer> getAllActiveTrainers();
}
