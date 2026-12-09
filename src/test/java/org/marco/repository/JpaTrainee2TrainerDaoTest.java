package org.marco.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.PersistenceException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.marco.TestPersistenceJPAConfig;
import org.marco.trainee.model.Trainee;
import org.marco.trainee2trainer.model.Trainee2Trainer;
import org.marco.trainee2trainer.repository.JpaTrainee2TrainerDao;
import org.marco.trainer.model.Trainer;
import org.marco.trainingType.model.TrainingType;
import org.marco.user.model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(SpringExtension.class)
@SpringJUnitConfig(TestPersistenceJPAConfig.class)
@Transactional
class JpaTrainee2TrainerDaoTest {

    @Autowired private JpaTrainee2TrainerDao relationshipDao;
    @PersistenceContext private EntityManager em;

    @Test
    void createRelationship_persistsReferences() {
        //Arrange
        TrainingType type = persistType();
        Trainee trainee = persistTrainee("Ana.Lopez");
        Trainer trainer = persistTrainer("Luis.Diaz", type);
        Trainee2Trainer relationship = new Trainee2Trainer(trainee, trainer);

        //Act
        relationshipDao.createTrainee2Trainer(relationship);
        em.flush();
        Long relationshipId = relationship.getId();
        Long traineeId = trainee.getId();
        Long trainerId = trainer.getId();
        em.clear();
        Trainee2Trainer persisted = em.find(Trainee2Trainer.class, relationshipId);

        //Assert
        assertNotNull(relationshipId);
        assertEquals(traineeId, persisted.getTrainee().getId());
        assertEquals(trainerId, persisted.getTrainer().getId());
    }

    @Test
    void findAllRelationshipsFromTrainee_returnsOnlyTargetTraineeRelationships() {
        //Arrange
        TrainingType type = persistType();
        Trainee target = persistTrainee("Target.User");
        Trainee other = persistTrainee("Other.User");
        Trainer shared = persistTrainer("Shared.Trainer", type);
        Trainer second = persistTrainer("Second.Trainer", type);
        Trainee2Trainer firstTargetRelationship = persistRelationship(target, shared);
        Trainee2Trainer secondTargetRelationship = persistRelationship(target, second);
        persistRelationship(other, shared);
        em.flush();
        List<Long> expectedIds = List.of(firstTargetRelationship.getId(), secondTargetRelationship.getId());
        Long targetId = target.getId();
        em.clear();
        Trainee targetReference = em.find(Trainee.class, targetId);

        //Act
        List<Trainee2Trainer> result = relationshipDao.findAllRelationshipsFromTrainee(targetReference);

        //Assert
        assertEquals(expectedIds.size(), result.size());
        assertEquals(expectedIds.stream().sorted().toList(),
                result.stream().map(Trainee2Trainer::getId).sorted().toList());
    }

    @Test
    void findAllRelationshipsFromTrainee_returnsEmptyWhenOnlyOtherTraineesHaveRelationships() {
        //Arrange
        TrainingType type = persistType();
        Trainee target = persistTrainee("Target.User");
        Trainee other = persistTrainee("Other.User");
        Trainer trainer = persistTrainer("Trainer.User", type);
        persistRelationship(other, trainer);
        em.flush();
        Long targetId = target.getId();
        em.clear();
        Trainee targetReference = em.find(Trainee.class, targetId);

        //Act
        List<Trainee2Trainer> result = relationshipDao.findAllRelationshipsFromTrainee(targetReference);

        //Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void existsByTraineeAndTrainer_checksExactPair() {
        //Arrange
        TrainingType type = persistType();
        Trainee target = persistTrainee("Target.User");
        Trainee other = persistTrainee("Other.User");
        Trainer targetTrainer = persistTrainer("Target.Trainer", type);
        Trainer otherTrainer = persistTrainer("Other.Trainer", type);
        persistRelationship(target, targetTrainer);
        persistRelationship(other, otherTrainer);
        em.flush();
        Long targetId = target.getId();
        Long targetTrainerId = targetTrainer.getId();
        Long otherTrainerId = otherTrainer.getId();
        em.clear();
        Trainee reloadedTrainee = em.find(Trainee.class, targetId);
        Trainer reloadedTargetTrainer = em.find(Trainer.class, targetTrainerId);
        Trainer reloadedOtherTrainer = em.find(Trainer.class, otherTrainerId);

        //Act
        boolean existingPair = relationshipDao.existsByTraineeAndTrainer(reloadedTrainee, reloadedTargetTrainer);
        boolean absentPair = relationshipDao.existsByTraineeAndTrainer(reloadedTrainee, reloadedOtherTrainer);

        //Assert
        assertTrue(existingPair);
        assertFalse(absentPair);
    }

    @Test
    void deleteRelationship_removesOnlyRelationship() {
        //Arrange
        TrainingType type = persistType();
        Trainee trainee = persistTrainee("Ana.Lopez");
        Trainer trainer = persistTrainer("Luis.Diaz", type);
        Trainee2Trainer relationship = persistRelationship(trainee, trainer);
        em.flush();
        Long relationshipId = relationship.getId();
        Long traineeId = trainee.getId();
        Long trainerId = trainer.getId();

        //Act
        long deletedId = relationshipDao.deleteTrainee2Trainer(relationship);
        em.flush();
        em.clear();

        //Assert
        assertEquals(relationshipId, deletedId);
        assertNull(em.find(Trainee2Trainer.class, relationshipId));
        assertNotNull(em.find(Trainee.class, traineeId));
        assertNotNull(em.find(Trainer.class, trainerId));
    }

    @Test
    void createRelationship_rejectsDuplicateTraineeTrainerPair() {
        //Arrange
        TrainingType type = persistType();
        Trainee trainee = persistTrainee("Ana.Lopez");
        Trainer trainer = persistTrainer("Luis.Diaz", type);
        persistRelationship(trainee, trainer);
        em.flush();
        Trainee2Trainer duplicate = new Trainee2Trainer(trainee, trainer);

        //Act / Assert
        assertThrows(PersistenceException.class, () -> {
            relationshipDao.createTrainee2Trainer(duplicate);
            em.flush();
        });
    }

    private TrainingType persistType() {
        TrainingType type = new TrainingType("fitness");
        em.persist(type);
        return type;
    }

    private Trainee persistTrainee(String username) {
        User user = new User("First", "Last", username, "TestPass01");
        em.persist(user);
        Trainee trainee = new Trainee(user, LocalDate.of(1995, 1, 1), "Address");
        em.persist(trainee);
        return trainee;
    }

    private Trainer persistTrainer(String username, TrainingType type) {
        User user = new User("Trainer", "Last", username, "TestPass01");
        em.persist(user);
        Trainer trainer = new Trainer(user, type);
        em.persist(trainer);
        return trainer;
    }

    private Trainee2Trainer persistRelationship(Trainee trainee, Trainer trainer) {
        Trainee2Trainer relationship = new Trainee2Trainer(trainee, trainer);
        em.persist(relationship);
        return relationship;
    }
}
