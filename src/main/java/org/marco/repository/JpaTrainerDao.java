package org.marco.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.marco.model.Trainee;
import org.marco.model.Trainer;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class JpaTrainerDao implements TrainerDao{

    @PersistenceContext
    private EntityManager em;

    @Override
    public Trainer createTrainer(Trainer trainer) {
        return null;
    }

    @Override
    public Optional<Trainer> findByUsername(String username) {
        return em.createQuery("SELECT t FROM Trainer t WHERE t.user.username = :username",Trainer.class)
                .setParameter("username",username)
                .getResultList()
                .stream()
                .findFirst();
    }

    @Override
    public Trainer updateTrainer(String username, Trainer trainer) {
        return null;
    }

    @Override
    public List<Trainer> getFreeTrainers(Trainee t) {
        return em.createQuery("SELECT trainer FROM Trainer trainer WHERE NOT EXISTS (SELECT trainee FROM Trainee trainee WHERE trainee = :t AND trainee MEMBER OF trainer.trainees)", Trainer.class)
                .setParameter("t",t)
                .getResultList()
                .stream()
                .toList();
    }
}
