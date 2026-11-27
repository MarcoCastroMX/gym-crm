package org.marco.repository;

import org.marco.model.Training;

import java.util.Optional;

public interface TrainingDao {
    Training createTraining(Training training);
    Optional<Training> findById(Long id);
}
