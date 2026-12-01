package org.marco.repository;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.marco.model.Trainer;
import org.marco.model.TrainingType;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class InMemoryTrainerDaoTest {
    private InMemoryTrainerDao trainerDao;
    private Map<String, Trainer> trainerMap;

    @BeforeEach
    void setUp(){
        trainerMap = new HashMap<>();
        trainerDao = new InMemoryTrainerDao();
        trainerDao.setTrainerMap(trainerMap);
    }

    @Test
    void createTrainer_whenTrainerIsReceive_trainerMapSizeIsBiggerByOne(){
        //Arrange
        Trainer trainer = new Trainer(1L,"Unit","Test","Unit.Test","12345", new TrainingType("Speacialization"));

        //Act
        Trainer receive = trainerDao.createTrainer(trainer);

        //Assert
        Assertions.assertEquals(1, trainerMap.size());
        Assertions.assertEquals(trainer, trainerMap.get("Unit.Test"));
        Assertions.assertEquals(trainer,receive);
    }

    @Test
    void findByUsername_whenUsernameExistsInMap_returnTrainer(){
        //Arrange
        String username = "Unit.Test";
        Trainer trainer = new Trainer(1L,"Unit","Test","Unit.Test","12345", new TrainingType("Speacialization"));
        trainerMap.put(username,trainer);

        //Act
        Optional<Trainer> receive = trainerDao.findByUsername(username);

        //Assert
        Assertions.assertEquals(trainer, receive.get());
    }

    @Test
    void findByUsername_whenUsernameNoExistInMap_returnEmptyOptional(){
        //Arrange
        String username = "Unit.Test";

        //Act
        Optional<Trainer> receive = trainerDao.findByUsername(username);

        //Assert
        Assertions.assertTrue(receive.isEmpty());
    }

    @Test
    void updateTrainer_whenTrainerIsUpdated_trainerMapSizeStillTheSame(){
        //Arrange
        String username = "Unit.Test";
        Trainer trainer = new Trainer(1L,"Unit","Test",username,"12345", new TrainingType("Speacialization"));
        trainerMap.put(username,trainer);

        Trainer newTrainer = new Trainer(1L,"Other","Data",username,"other password", new TrainingType("Other Specialization"));

        //Act
        Trainer receive = trainerDao.updateTrainer(username,newTrainer);

        //Assert
        Assertions.assertEquals(1,trainerMap.size());
        Assertions.assertEquals("Other",trainerMap.get(username).getFirstName());
        Assertions.assertEquals("Data",trainerMap.get(username).getLastName());
        Assertions.assertEquals("other password",trainerMap.get(username).getPassword());
        Assertions.assertEquals("Other Specialization",trainerMap.get(username).getSpecialization().getName());

        Assertions.assertEquals(newTrainer,receive);
    }
}
