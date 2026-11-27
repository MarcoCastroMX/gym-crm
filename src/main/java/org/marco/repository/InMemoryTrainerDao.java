package org.marco.repository;

import org.marco.model.Trainer;
import org.springframework.stereotype.Repository;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Repository
public class InMemoryTrainerDao implements TrainerDao{
    Map<String, Trainer> trainerMap = new HashMap<>();

    @Override
    public Trainer createTrainer(Trainer trainer) {
        trainerMap.put(trainer.getUsername(),trainer);
        return trainer;
    }

    @Override
    public Optional<Trainer> findByUsername(String username) {
        return Optional.of(trainerMap.get(username));
    }

    @Override
    public Trainer updateTrainer(String username, Trainer trainer) {
        trainerMap.put(username,trainer);
        return trainer;
    }
}
