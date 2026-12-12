package org.marco.trainingType.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.marco.trainingType.model.TrainingType;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class JpaTrainingTypeDao implements TrainingTypeDao{

    @PersistenceContext
    private EntityManager em;

    @Override
    public TrainingType createTrainingType(TrainingType type) {
        em.persist(type);
        return type;
    }

    @Override
    public Optional<TrainingType> findTrainingTypeByName(String name) {
        return em.createQuery("SELECT t FROM TrainingType t WHERE t.name = :name",TrainingType.class)
                .setParameter("name",name)
                .getResultList()
                .stream()
                .findFirst();
    }

    @Override
    public List<TrainingType> findAllTrainingTypes() {
        return em.createQuery("SELECT t FROM TrainingType t",TrainingType.class)
                .getResultList();
    }
}
