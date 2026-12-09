package org.marco.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.marco.TestPersistenceJPAConfig;
import org.marco.trainee.model.Trainee;
import org.marco.trainee.repository.JpaTraineeDao;
import org.marco.trainer.model.Trainer;
import org.marco.training.model.Training;
import org.marco.trainingType.model.TrainingType;
import org.marco.user.model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(SpringExtension.class)
@SpringJUnitConfig(TestPersistenceJPAConfig.class)
@Transactional
class JpaTraineeDaoTest {

    @Autowired private JpaTraineeDao traineeDao;
    @PersistenceContext private EntityManager em;

    @Test
    void createTrainee_persistsTraineeWithUserAndProfileData() {
        //Arrange
        User user = persistUser("Ana", "Lopez", "Ana.Lopez");
        Trainee trainee = new Trainee(user, LocalDate.of(1998, 4, 12), "Calle Uno");

        //Act
        traineeDao.createTrainee(trainee);
        em.flush();
        Long traineeId = trainee.getId();
        Long userId = user.getId();
        em.clear();
        Trainee persisted = em.find(Trainee.class, traineeId);

        //Assert
        assertNotNull(traineeId);
        assertEquals(userId, persisted.getUser().getId());
        assertEquals(LocalDate.of(1998, 4, 12), persisted.getDateOfBirth());
        assertEquals("Calle Uno", persisted.getAddress());
    }

    @Test
    void findByUsername_returnsMatchingTrainee() {
        //Arrange
        Trainee first = persistTrainee("Ana", "Lopez", "Ana.Lopez", "Address 1");
        Trainee expected = persistTrainee("Luis", "Diaz", "Luis.Diaz", "Address 2");
        em.flush();
        Long expectedId = expected.getId();
        em.clear();

        //Act
        Optional<Trainee> result = traineeDao.findByUsername("Luis.Diaz");

        //Assert
        assertTrue(result.isPresent());
        assertEquals(expectedId, result.orElseThrow().getId());
        assertEquals("Luis.Diaz", result.orElseThrow().getUser().getUsername());
        assertNotEquals(first.getId(), result.orElseThrow().getId());
    }

    @Test
    void findByUsername_returnsEmptyWhenUsernameDoesNotExist() {
        //Arrange
        persistTrainee("Ana", "Lopez", "Ana.Lopez", "Address 1");
        em.flush();
        em.clear();

        //Act
        Optional<Trainee> result = traineeDao.findByUsername("Missing.User");

        //Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void deleteTrainee_removesTraineeUserAndTrainingButPreservesOtherReferences() {
        //Arrange
        TrainingType type = new TrainingType("fitness");
        em.persist(type);
        User traineeUser = persistUser("Ana", "Lopez", "Ana.Lopez");
        Trainee trainee = new Trainee(traineeUser, LocalDate.of(1998, 4, 12), "Address");
        em.persist(trainee);
        User trainerUser = persistUser("Luis", "Diaz", "Luis.Diaz");
        Trainer trainer = new Trainer(trainerUser, type);
        em.persist(trainer);
        Training training = new Training(trainee, trainer, "Session", type,
                LocalDate.of(2026, 12, 1), 45);
        em.persist(training);
        em.flush();
        Long traineeId = trainee.getId();
        Long traineeUserId = traineeUser.getId();
        Long trainingId = training.getId();
        Long trainerId = trainer.getId();
        Long trainerUserId = trainerUser.getId();
        Long typeId = type.getId();
        em.flush();
        em.clear();
        trainee = em.find(Trainee.class, traineeId);

        //Act
        long deletedId = traineeDao.deleteTrainee(trainee);
        em.flush();
        em.clear();

        //Assert
        assertEquals(traineeId, deletedId);
        assertNull(em.find(Trainee.class, traineeId));
        assertNull(em.find(User.class, traineeUserId));
        assertNull(em.find(Training.class, trainingId));
        assertNotNull(em.find(Trainer.class, trainerId));
        assertNotNull(em.find(User.class, trainerUserId));
        assertNotNull(em.find(TrainingType.class, typeId));
    }

    private User persistUser(String firstName, String lastName, String username) {
        User user = new User(firstName, lastName, username, "TestPass01");
        em.persist(user);
        return user;
    }

    private Trainee persistTrainee(String firstName, String lastName, String username, String address) {
        User user = persistUser(firstName, lastName, username);
        Trainee trainee = new Trainee(user, LocalDate.of(1998, 4, 12), address);
        em.persist(trainee);
        return trainee;
    }
}
