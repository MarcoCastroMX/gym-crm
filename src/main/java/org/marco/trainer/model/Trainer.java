package org.marco.trainer.model;

import jakarta.persistence.*;
import org.marco.trainingType.model.TrainingType;
import org.marco.user.model.User;

@Entity
@Table(name = "Trainer")
public class Trainer{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID")
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "Specialization", nullable = false)
    private TrainingType specialization;

    @OneToOne(optional = false)
    @JoinColumn(name = "User Id", nullable = false)
    private User user;

    public Trainer(User user, TrainingType specialization) {
        this.user = user;
        this.specialization = specialization;
    }

    public Trainer(){}

    public Long getId() {
        return id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public TrainingType getSpecialization() {
        return specialization;
    }

    public void setSpecialization(TrainingType specialization) {
        this.specialization = specialization;
    }

}
