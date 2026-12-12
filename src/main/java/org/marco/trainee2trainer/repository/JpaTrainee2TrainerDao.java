package org.marco.trainee2trainer.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.marco.trainee.model.Trainee;
import org.marco.trainee2trainer.model.Trainee2Trainer;
import org.marco.trainer.model.Trainer;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class JpaTrainee2TrainerDao implements Trainee2TrainerDao {

    @PersistenceContext
    private EntityManager em;

    @Override
    public Trainee2Trainer createTrainee2Trainer(Trainee2Trainer trainee2Trainer) {
        em.persist(trainee2Trainer);
        return trainee2Trainer;
    }

    @Override
    public List<Trainee2Trainer> findAllRelationshipsFromTrainee(Trainee trainee) {
        return em.createQuery("SELECT t FROM Trainee2Trainer t WHERE t.trainee = :trainee",Trainee2Trainer.class)
                .setParameter("trainee",trainee)
                .getResultList();
    }

    @Override
    public List<Trainee2Trainer> findAllRelationshipsFromTrainer(Trainer trainer) {
        return em.createQuery("SELECT t FROM Trainee2Trainer t WHERE t.trainer = :trainer",Trainee2Trainer.class)
                .setParameter("trainer",trainer)
                .getResultList();
    }

    @Override
    public boolean existsByTraineeAndTrainer(Trainee trainee, Trainer trainer) {
        return !em.createQuery(
                        "SELECT t FROM Trainee2Trainer t WHERE t.trainee = :trainee AND t.trainer = :trainer",
                        Trainee2Trainer.class)
                .setParameter("trainee", trainee)
                .setParameter("trainer", trainer)
                .setMaxResults(1)
                .getResultList()
                .isEmpty();
    }

    @Override
    public long deleteTrainee2Trainer(Trainee2Trainer trainee2Trainer) {
        long id = trainee2Trainer.getId();
        em.remove(trainee2Trainer);
        return id;
    }
}
