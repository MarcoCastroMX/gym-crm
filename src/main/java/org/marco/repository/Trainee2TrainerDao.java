package org.marco.repository;

import org.marco.model.Trainee;
import org.marco.model.Trainee2Trainer;
import org.marco.model.Trainer;

import java.util.List;

public interface Trainee2TrainerDao {
    Trainee2Trainer createTrainee2Trainer(Trainee2Trainer trainee2Trainer);
    List<Trainee2Trainer> findAllRelationshipsFromTrainee(Trainee trainee);
    boolean existsByTraineeAndTrainer(Trainee trainee, Trainer trainer);
    long deleteTrainee2Trainer(Trainee2Trainer trainee2Trainer);
}
