package org.marco.training.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.*;
import org.marco.trainee.model.Trainee;
import org.marco.trainer.model.Trainer;
import org.marco.training.model.Training;
import org.marco.trainingType.model.TrainingType;
import org.marco.user.model.User;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

@Repository
public class JpaTrainingDao implements TrainingDao{

    @PersistenceContext
    private EntityManager em;

    @Override
    public Training createTraining(Training training) {
        em.persist(training);
        return training;
    }

    @Override
    public Optional<Training> findById(Long id) {
        Training value = em.find(Training.class, id);
        if(value == null){
            return Optional.empty();
        }
        return Optional.of(value);
    }

    @Override
    public List<Training> findAllTrainingsFromTraineeByCriteria(Trainee trainee, LocalDate from, LocalDate to, String trainerName, TrainingType type) {
        if(trainee == null){
            throw new IllegalArgumentException("Trainee is required");
        }
        CriteriaBuilder criteriaBuilder = em.getCriteriaBuilder();
        CriteriaQuery<Training> criteriaQuery = criteriaBuilder.createQuery(Training.class);
        Root<Training> root = criteriaQuery.from(Training.class);
        List<Predicate> predicates = new ArrayList<>();

        predicates.add(criteriaBuilder.equal(root.get("trainee"),trainee));

        if(from != null){
            predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("date"),from));
        }
        if(to != null){
            predicates.add(criteriaBuilder.lessThanOrEqualTo(root.get("date"),to));
        }
        if(trainerName != null){

            Join<Training, Trainer> trainer = root.join("trainer");
            Join<Trainer, User> user = trainer.join("user");

            Predicate fullName = criteriaBuilder.equal(criteriaBuilder.lower(criteriaBuilder.concat(criteriaBuilder.concat(user.get("firstName")," "),user.get("lastName"))),trainerName.toLowerCase(Locale.ROOT));
            Predicate nameInFirstName = criteriaBuilder.like(criteriaBuilder.lower(user.get("firstName")),"%"+trainerName.toLowerCase(Locale.ROOT)+"%");
            Predicate nameInLastName = criteriaBuilder.like(criteriaBuilder.lower(user.get("lastName")),"%"+trainerName.toLowerCase(Locale.ROOT)+"%");

            predicates.add(criteriaBuilder.or(fullName,criteriaBuilder.or(nameInFirstName,nameInLastName)));
        }
        if(type != null){
            predicates.add(criteriaBuilder.equal(root.get("type"),type));
        }

        criteriaQuery.select(root).where(predicates);

        TypedQuery<Training> query = em.createQuery(criteriaQuery);
        List<Training> results = query.getResultList();
        return results;
    }

    @Override
    public List<Training> findAllTrainingsFromTrainersByCriteria(Trainer trainer, LocalDate from, LocalDate to, String traineeName) {
        if(trainer == null){
            throw new IllegalArgumentException("Trainer is required");
        }
        CriteriaBuilder criteriaBuilder = em.getCriteriaBuilder();
        CriteriaQuery<Training> criteriaQuery = criteriaBuilder.createQuery(Training.class);
        Root<Training> root = criteriaQuery.from(Training.class);
        List<Predicate> predicates = new ArrayList<>();

        predicates.add(criteriaBuilder.equal(root.get("trainer"),trainer));

        if(from != null){
            predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("date"),from));
        }
        if(to != null){
            predicates.add(criteriaBuilder.lessThanOrEqualTo(root.get("date"),to));
        }
        if(traineeName != null){

            Join<Training,Trainee> trainee = root.join("trainee");
            Join<Trainee, User> user = trainee.join("user");

            Predicate fullName = criteriaBuilder.equal(criteriaBuilder.lower(criteriaBuilder.concat(criteriaBuilder.concat(user.get("firstName")," "),user.get("lastName"))),traineeName.toLowerCase(Locale.ROOT));
            Predicate nameInFirstName = criteriaBuilder.like(criteriaBuilder.lower(user.get("firstName")),"%"+traineeName.toLowerCase(Locale.ROOT)+"%");
            Predicate nameInLastName = criteriaBuilder.like(criteriaBuilder.lower(user.get("lastName")),"%"+traineeName.toLowerCase(Locale.ROOT)+"%");

            predicates.add(criteriaBuilder.or(fullName,criteriaBuilder.or(nameInFirstName,nameInLastName)));
        }

        criteriaQuery.select(root).where(predicates);

        TypedQuery<Training> query = em.createQuery(criteriaQuery);
        List<Training> results = query.getResultList();
        return results;
    }
}
