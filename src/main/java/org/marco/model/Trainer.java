package org.marco.model;

public class Trainer extends User{
    private TrainingType specialization;

    public Trainer(Long id, String firstName, String lastName, String username, String password, TrainingType specialization) {
        super(id,firstName, lastName, username, password);
        this.specialization = specialization;
    }

    public TrainingType getSpecialization() {
        return specialization;
    }

    public void setSpecialization(TrainingType specialization) {
        this.specialization = specialization;
    }
}
