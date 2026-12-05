package org.marco.model;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "Trainee")
public class Trainee {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID")
    private Long id;

    @Column(name = "Date of Birth")
    private LocalDate dateOfBirth;

    @Column(name = "Address")
    private String address;

    @OneToOne(optional = false, cascade = CascadeType.REMOVE)
    @JoinColumn(name = "UserId", nullable = false)
    private User user;

    @ManyToMany
    @JoinTable(
            name = "Trainee Trainer",
            joinColumns = @JoinColumn(name = "TraineeId"),
            inverseJoinColumns = @JoinColumn(name = "TrainerId"),
            uniqueConstraints = { @UniqueConstraint(columnNames = {"TraineeId","TrainerId"})}
    )
    private List<Trainer> trainers;

    @OneToMany(mappedBy = "trainee", cascade = CascadeType.REMOVE)
    private List<Training> trainings;

    public Trainee(User user, LocalDate dateOfBirth, String address) {
        this.user = user;
        this.dateOfBirth = dateOfBirth;
        this.address = address;
        this.trainers = new ArrayList<>();
    }

    public Trainee(){
        this.trainers = new ArrayList<>();
    }

    public Long getId() {
        return id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public List<Trainer> getTrainers() {
        return trainers;
    }

    public void setTrainers(List<Trainer> trainers) {
        this.trainers = trainers;
    }

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(LocalDate dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }
}
