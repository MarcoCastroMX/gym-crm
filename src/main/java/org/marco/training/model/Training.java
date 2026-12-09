package org.marco.training.model;

import jakarta.persistence.*;
import org.marco.trainee.model.Trainee;
import org.marco.trainer.model.Trainer;
import org.marco.trainingType.model.TrainingType;

import java.time.LocalDate;

@Entity
@Table(name = "Training")
public class Training {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID")
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "Trainee Id", nullable = false)
    private Trainee trainee;

    @ManyToOne(optional = false)
    @JoinColumn(name = "Trainer Id",nullable = false)
    private Trainer trainer;

    @Column(name = "Training Name", nullable = false)
    private String name;

    @ManyToOne(optional = false)
    @JoinColumn(name = "Training Type Id", nullable = false)
    private TrainingType type;

    @Column(name = "Training Date", nullable = false)
    private LocalDate date;

    @Column(name = "Training Duration",nullable = false, check = @CheckConstraint(constraint = "`Training Duration` > 0"))
    private int duration;

    public Training(Trainee trainee, Trainer trainer, String name, TrainingType type, LocalDate date, int duration) {
        this.trainee = trainee;
        this.trainer = trainer;
        this.name = name;
        this.type = type;
        this.date = date;
        this.duration = duration;
    }

    public Training(){}

    public Long getId() {
        return id;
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

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public TrainingType getType() {
        return type;
    }

    public void setType(TrainingType type) {
        this.type = type;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public int getDuration() {
        return duration;
    }

    public void setDuration(int duration) {
        this.duration = duration;
    }
}
