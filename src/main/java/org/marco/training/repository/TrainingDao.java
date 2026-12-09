package org.marco.training.repository;

import org.marco.trainee.model.Trainee;
import org.marco.trainer.model.Trainer;
import org.marco.training.model.Training;
import org.marco.trainingType.model.TrainingType;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface TrainingDao {
    Training createTraining(Training training);
    Optional<Training> findById(Long id);
    List<Training> findAllTrainingsFromTraineeByCriteria(Trainee trainee, LocalDate from, LocalDate to, String trainerName, TrainingType type);
    List<Training> findAllTrainingsFromTrainersByCriteria(Trainer trainer, LocalDate from, LocalDate to, String traineeName);
}
