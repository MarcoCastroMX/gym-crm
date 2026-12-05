package org.marco.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.marco.model.Training;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class JpaTrainingDao implements TrainingDao{

    @PersistenceContext
    private EntityManager em;

    @Override
    public Training createTraining(Training training) {
        return null;
    }

    @Override
    public Optional<Training> findById(Long id) {
        return Optional.empty();
    }
}
