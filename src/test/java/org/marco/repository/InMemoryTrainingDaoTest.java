package org.marco.repository;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.marco.model.Training;
import org.marco.model.TrainingType;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class InMemoryTrainingDaoTest {

    private InMemoryTrainingDao trainingDao;
    private Map<Long, Training> trainingMap;

    @BeforeEach
    void setUp(){
        trainingMap = new HashMap<>();
        trainingDao = new InMemoryTrainingDao();
        trainingDao.setTrainingMap(trainingMap);
    }

    @Test
    void createTraining_whenTrainingIsReceive_saveItInMap(){
        //Arrange
        Training training = new Training(10L,1L,2L,"Training",new TrainingType("Test"),LocalDate.of(2026,12,1),60);

        //Act
        Training receive = trainingDao.createTraining(training);

        //Assert
        Assertions.assertEquals(1,trainingMap.size());
        Assertions.assertEquals(training,trainingMap.get(10L));
        Assertions.assertEquals(training,receive);
    }

    @Test
    void findById_whenTrainingExists_returnTraining(){
        //Arrange
        long id = 1L;
        Training training = new Training(id,1L,2L,"Training",new TrainingType("Test"),LocalDate.of(2026,12,1),60);
        trainingMap.put(id,training);
        //Act
        Optional<Training> receive = trainingDao.findById(id);

        //Assert
        Assertions.assertEquals(training,receive.get());
    }

    @Test
    void findById_whenTrainingNoExists_returnEmptyOptional(){
        //Arrange
        long id = 1L;
        Training training = new Training(10L,1L,2L,"Training",new TrainingType("Test"),LocalDate.of(2026,12,1),60);
        trainingMap.put(10L,training);

        //Act
        Optional<Training> receive = trainingDao.findById(id);

        //Assert
        Assertions.assertTrue(receive.isEmpty());
    }
}
