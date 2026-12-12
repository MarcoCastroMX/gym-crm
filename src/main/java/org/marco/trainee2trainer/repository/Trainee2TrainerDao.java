package org.marco.trainee2trainer.repository;

import org.marco.trainee.model.Trainee;
import org.marco.trainee2trainer.model.Trainee2Trainer;
import org.marco.trainer.model.Trainer;

import java.util.List;

public interface Trainee2TrainerDao {
    Trainee2Trainer createTrainee2Trainer(Trainee2Trainer trainee2Trainer);
    List<Trainee2Trainer> findAllRelationshipsFromTrainee(Trainee trainee);
    List<Trainee2Trainer> findAllRelationshipsFromTrainer(Trainer trainer);
    boolean existsByTraineeAndTrainer(Trainee trainee, Trainer trainer);
    long deleteTrainee2Trainer(Trainee2Trainer trainee2Trainer);
}
