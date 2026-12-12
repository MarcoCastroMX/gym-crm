package org.marco.trainee.dto;

import org.marco.trainee.model.Trainee;
import org.marco.trainee2trainer.model.Trainee2Trainer;

import java.util.List;

public record TraineeAndRelationsDTO(
        Trainee trainee,
        List<Trainee2Trainer> relations
) {
}
