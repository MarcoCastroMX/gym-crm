package org.marco.repository;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.marco.model.Trainee;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class InMemoryTraineeDaoTest {

    private InMemoryTraineeDao traineeDao;
    private Map<String, Trainee> traineeMap;

    @BeforeEach
    void setUp(){
        traineeMap = new HashMap<>();
        traineeDao = new InMemoryTraineeDao();
        traineeDao.setTraineeMap(traineeMap);
    }

    @Test
    void createTrainee_whenTraineeIsReceive_traineeMapSizeIsBiggerByOne(){
        //Arrange
        Trainee trainee = new Trainee(1L,"Unit","Test","Unit.Test","12345", LocalDate.of(2026,12,1),"Address #1");

        //Act
        Trainee receive = traineeDao.createTrainee(trainee);

        //Assert
        Assertions.assertEquals(1,traineeMap.size());
        Assertions.assertEquals(trainee, traineeMap.get("Unit.Test"));
        Assertions.assertEquals(trainee,receive);
    }

    @Test
    void findByUsername_whenUsernameExistsInMap_returnTrainee(){
        //Arrange
        String username = "Unit.Test";
        Trainee trainee = new Trainee(1L,"Unit","Test",username,"12345", LocalDate.of(2026,12,1),"Address #1");
        traineeMap.put(username,trainee);

        //Act
        Optional<Trainee> receive = traineeDao.findByUsername(username);

        //Assert
        Assertions.assertEquals(trainee, receive.get());
    }

    @Test
    void findByUsername_whenUsernameNoExistInMap_returnEmptyOptional(){
        //Arrange
        String username = "Unit.Test";

        //Act
        Optional<Trainee> receive = traineeDao.findByUsername(username);

        //Assert
        Assertions.assertTrue(receive.isEmpty());
    }

    @Test
    void updateTrainee_whenTraineeIsUpdated_traineeMapSizeStillTheSame(){
        //Arrange
        String username = "Unit.Test";
        Trainee trainee = new Trainee(1L,"Unit","Test",username,"12345", LocalDate.of(2026,12,1),"Address #1");
        traineeMap.put(username,trainee);

        Trainee newTrainee = new Trainee(1L,"Other","Data",username,"other password", LocalDate.of(1999,9,9),"Other Address");

        //Act
        Trainee receive = traineeDao.updateTrainee(username,newTrainee);

        //Assert
        Assertions.assertEquals(1,traineeMap.size());
        Assertions.assertEquals("Other",traineeMap.get(username).getFirstName());
        Assertions.assertEquals("Data",traineeMap.get(username).getLastName());
        Assertions.assertEquals("other password",traineeMap.get(username).getPassword());
        Assertions.assertEquals(LocalDate.of(1999,9,9),traineeMap.get(username).getDateOfBirth());
        Assertions.assertEquals("Other Address",traineeMap.get(username).getAddress());

        Assertions.assertEquals(newTrainee,receive);
    }

    @Test
    void deleteTrainee_whenTraineeIsDeleted_traineeMapSizeReduceByOne(){
        //Arrange
        String username = "Unit.Test";
        Trainee trainee = new Trainee(1L,"Unit","Test",username,"12345", LocalDate.of(2026,12,1),"Address #1");
        Trainee otherTrainee = new Trainee(2L,"Other","Data","Other.Data","other password", LocalDate.of(1999,9,9),"Other Address");
        traineeMap.put(username,trainee);
        traineeMap.put("Other.Data",otherTrainee);

        //Act
        long id = traineeDao.deleteTrainee(username);

        //Assert
        Assertions.assertEquals(1,traineeMap.size());
        Assertions.assertFalse(traineeMap.containsKey(username));
        Assertions.assertEquals(1L,id);
    }
}
