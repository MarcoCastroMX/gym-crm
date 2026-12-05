package org.marco.repository;

import org.marco.model.TrainingType;

import java.util.Optional;

public interface TrainingTypeDao {
    TrainingType createTrainingType(TrainingType type);
    Optional<TrainingType> findTrainingTypeByName(String name);
}
