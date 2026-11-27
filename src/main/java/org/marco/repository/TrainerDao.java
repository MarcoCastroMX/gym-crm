package org.marco.repository;

import org.marco.model.Trainer;

import java.util.Optional;

public interface TrainerDao {
    Trainer createTrainer(Trainer trainer);
    Optional<Trainer> findByUsername(String username);
    Trainer updateTrainer(String username, Trainer trainer);
}
