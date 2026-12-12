package org.marco.trainer.dto;

import org.marco.trainee2trainer.model.Trainee2Trainer;
import org.marco.trainer.model.Trainer;

import java.util.List;

public record TrainerAndRelationsDTO(
        Trainer trainer,
        List<Trainee2Trainer> relations
) {
}
