package org.marco.repository;

import org.marco.model.Trainee;
import org.marco.model.Trainer;
import org.marco.model.Training;
import org.marco.model.TrainingType;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface TrainingDao {
    Training createTraining(Training training);
    Optional<Training> findById(Long id);
    List<Training> findAllTrainingsFromTraineeByCriteria(Trainee trainee, LocalDate from, LocalDate to, String trainerName, TrainingType type);
    List<Training> findAllTrainingsFromTrainersByCriteria(Trainer trainer, LocalDate from, LocalDate to, String traineeName);
}
