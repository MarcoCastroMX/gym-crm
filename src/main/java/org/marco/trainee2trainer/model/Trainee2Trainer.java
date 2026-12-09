package org.marco.trainee2trainer.model;

import jakarta.persistence.*;
import org.marco.trainee.model.Trainee;
import org.marco.trainer.model.Trainer;

@Entity
@Table(name = "Trainee2Trainer",uniqueConstraints = {@UniqueConstraint(columnNames = {"Trainee Id","Trainer Id"})})
public class Trainee2Trainer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID")
    private Long id;

    @ManyToOne
    @JoinColumn(name = "Trainee Id", nullable = false)
    private Trainee trainee;

    @ManyToOne
    @JoinColumn(name = "Trainer Id", nullable = false)
    private Trainer trainer;

    public Trainee2Trainer(Trainee trainee, Trainer trainer){
        this.trainee = trainee;
        this.trainer = trainer;
    }

    public Trainee2Trainer(){}

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Trainee getTrainee() {
        return trainee;
    }

    public void setTrainee(Trainee trainee) {
        this.trainee = trainee;
    }

    public Trainer getTrainer() {
        return trainer;
    }

    public void setTrainer(Trainer trainer) {
        this.trainer = trainer;
    }
}
