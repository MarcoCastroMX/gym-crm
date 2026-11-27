package org.marco.model;

public class Trainer extends User{
    private String specialization;

    public Trainer(Long id, String firstName, String lastName, String username, String password, String specialization) {
        super(id,firstName, lastName, username, password);
        this.specialization = specialization;
    }

    public String getSpecialization() {
        return specialization;
    }

    public void setSpecialization(String specialization) {
        this.specialization = specialization;
    }
}
