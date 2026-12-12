package org.marco.trainingType.repository;

import org.marco.trainingType.model.TrainingType;

import java.util.List;
import java.util.Optional;

public interface TrainingTypeDao {
    TrainingType createTrainingType(TrainingType type);
    Optional<TrainingType> findTrainingTypeByName(String name);
    List<TrainingType> findAllTrainingTypes();
}
