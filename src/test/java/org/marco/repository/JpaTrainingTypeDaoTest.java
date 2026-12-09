package org.marco.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.marco.TestPersistenceJPAConfig;
import org.marco.trainingType.model.TrainingType;
import org.marco.trainingType.repository.JpaTrainingTypeDao;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(SpringExtension.class)
@SpringJUnitConfig(TestPersistenceJPAConfig.class)
@Transactional
class JpaTrainingTypeDaoTest {

    @Autowired private JpaTrainingTypeDao trainingTypeDao;
    @PersistenceContext private EntityManager em;

    @Test
    void createTrainingType_persistsAndReturnsType() {
        //Arrange
        TrainingType type = new TrainingType("yoga");

        //Act
        TrainingType saved = trainingTypeDao.createTrainingType(type);
        em.flush();
        Long id = saved.getId();
        em.clear();
        TrainingType persisted = em.find(TrainingType.class, id);

        //Assert
        assertNotNull(id);
        assertEquals("yoga", persisted.getName());
    }

    @Test
    void findTrainingTypeByName_returnsMatchingType() {
        //Arrange
        em.persist(new TrainingType("fitness"));
        TrainingType expected = new TrainingType("yoga");
        em.persist(expected);
        em.flush();
        Long expectedId = expected.getId();
        em.clear();

        //Act
        Optional<TrainingType> result = trainingTypeDao.findTrainingTypeByName("yoga");

        //Assert
        assertTrue(result.isPresent());
        assertEquals(expectedId, result.orElseThrow().getId());
        assertEquals("yoga", result.orElseThrow().getName());
    }

    @Test
    void findTrainingTypeByName_returnsEmptyWhenNameDoesNotExist() {
        //Arrange
        em.persist(new TrainingType("fitness"));
        em.flush();
        em.clear();

        //Act
        Optional<TrainingType> result = trainingTypeDao.findTrainingTypeByName("yoga");

        //Assert
        assertTrue(result.isEmpty());
    }
}
