package org.marco.trainee.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.marco.trainee.model.Trainee;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class JpaTraineeDao implements TraineeDao{

    @PersistenceContext
    private EntityManager em;

    @Override
    public Trainee createTrainee(Trainee trainee) {
        em.persist(trainee);
        return trainee;
    }

    @Override
    public Optional<Trainee> findByUsername(String username) {
        return em.createQuery("SELECT t FROM Trainee t WHERE t.user.username = :username",Trainee.class)
                .setParameter("username",username)
                .getResultList()
                .stream()
                .findFirst();
    }

    @Override
    public long deleteTrainee(Trainee trainee) {
        long id = trainee.getId();
        em.remove(trainee);
        return id;
    }
}
