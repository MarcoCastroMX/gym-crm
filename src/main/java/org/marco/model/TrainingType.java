package org.marco.model;

import jakarta.persistence.*;

@Entity
@Table(name = "Training Type")
public class TrainingType {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID")
    private Long id;

    @Column(name = "Training Type Name", nullable = false)
    private String name;

    public TrainingType(String name) {
        this.name = name;
    }

    public TrainingType(){}

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
