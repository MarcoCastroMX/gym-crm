package org.marco.repository;

import org.marco.model.Trainer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Repository
public class InMemoryTrainerDao implements TrainerDao{
    private Map<String, Trainer> trainerMap;

    @Override
    public Trainer createTrainer(Trainer trainer) {
        trainerMap.put(trainer.getUsername(),trainer);
        return trainer;
    }

    @Override
    public Optional<Trainer> findByUsername(String username) {
        Trainer trainer = trainerMap.get(username);
        if(trainer == null){
            return Optional.empty();
        }
        return Optional.of(trainer);
    }

    @Override
    public Trainer updateTrainer(String username, Trainer trainer) {
        trainerMap.put(username,trainer);
        return trainer;
    }

    @Autowired
    public void setTrainerMap(Map<String, Trainer> trainerMap){
        this.trainerMap = trainerMap;
    }
}
