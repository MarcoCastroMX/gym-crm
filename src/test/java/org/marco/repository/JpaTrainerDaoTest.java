package org.marco.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.junit.jupiter.api.Test;
import org.marco.TestPersistenceJPAConfig;
import org.marco.trainer.model.Trainer;
import org.marco.trainingType.model.TrainingType;
import org.marco.trainer.repository.JpaTrainerDao;
import org.marco.user.model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringJUnitConfig(TestPersistenceJPAConfig.class)
@Transactional
class JpaTrainerDaoTest {

    @PersistenceContext
    private EntityManager em;

    @Autowired
    private JpaTrainerDao trainerDao;

    @Test
    void createTrainer_persistsTrainerWithUserAndSpecialization() {
        //Arrange
        TrainingType specialization = new TrainingType("Yoga");
        em.persist(specialization);
        User user = new User("Ana", "Lopez", "Ana.Lopez", "Pass12345");
        em.persist(user);
        Trainer trainer = new Trainer(user, specialization);

        //Act
        Trainer savedTrainer = trainerDao.createTrainer(trainer);
        em.flush();
        Long trainerId = savedTrainer.getId();
        Long userId = user.getId();
        Long specializationId = specialization.getId();
        em.clear();

        //Assert
        assertNotNull(trainerId);
        Trainer reloadedTrainer = em.find(Trainer.class, trainerId);
        assertNotNull(reloadedTrainer);
        assertEquals(userId, reloadedTrainer.getUser().getId());
        assertEquals(specializationId, reloadedTrainer.getSpecialization().getId());
    }

    @Test
    void findByUsername_returnsMatchingTrainer() {
        //Arrange
        TrainingType specialization = new TrainingType("Fitness");
        em.persist(specialization);
        Trainer firstTrainer = createTrainerForTest("ana.lopez", true, specialization);
        Trainer expectedTrainer = createTrainerForTest("luis.diaz", true, specialization);
        em.persist(firstTrainer);
        em.persist(expectedTrainer);
        em.flush();
        Long expectedId = expectedTrainer.getId();
        em.clear();

        //Act
        Optional<Trainer> result = trainerDao.findByUsername("luis.diaz");

        //Assert
        assertTrue(result.isPresent());
        assertEquals(expectedId, result.get().getId());
        assertEquals("luis.diaz", result.get().getUser().getUsername());
    }

    @Test
    void findByUsername_returnsEmptyWhenUsernameDoesNotExist() {
        //Arrange
        TrainingType specialization = new TrainingType("Fitness");
        em.persist(specialization);
        em.persist(createTrainerForTest("ana.lopez", true, specialization));
        em.flush();
        em.clear();

        //Act
        Optional<Trainer> result = trainerDao.findByUsername("unknown.user");

        //Assert
        assertFalse(result.isPresent());
    }

    @Test
    void getAllActiveTrainers_returnsOnlyActiveTrainers() {
        //Arrange
        TrainingType specialization = new TrainingType("Fitness");
        em.persist(specialization);
        Trainer activeTrainerOne = createTrainerForTest("ana.lopez", true, specialization);
        Trainer activeTrainerTwo = createTrainerForTest("luis.diaz", true, specialization);
        Trainer inactiveTrainer = createTrainerForTest("mario.ruiz", false, specialization);
        em.persist(activeTrainerOne);
        em.persist(activeTrainerTwo);
        em.persist(inactiveTrainer);
        em.flush();
        Set<Long> expectedIds = Set.of(activeTrainerOne.getId(), activeTrainerTwo.getId());
        em.clear();

        //Act
        List<Trainer> result = trainerDao.getAllActiveTrainers();

        //Assert
        Set<Long> actualIds = result.stream().map(Trainer::getId).collect(Collectors.toSet());
        assertEquals(2, result.size());
        assertEquals(expectedIds, actualIds);
    }

    @Test
    void getAllActiveTrainers_returnsEmptyWhenAllTrainersAreInactive() {
        //Arrange
        TrainingType specialization = new TrainingType("Fitness");
        em.persist(specialization);
        em.persist(createTrainerForTest("ana.lopez", false, specialization));
        em.flush();
        em.clear();

        //Act
        List<Trainer> result = trainerDao.getAllActiveTrainers();

        //Assert
        assertTrue(result.isEmpty());
    }

    private Trainer createTrainerForTest(String username, boolean active, TrainingType specialization) {
        String[] nameParts = username.split("\\.");
        User user = new User(nameParts[0], nameParts[1], username, "Pass12345");
        user.setActive(active);
        em.persist(user);
        return new Trainer(user, specialization);
    }
}
