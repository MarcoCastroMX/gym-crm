package org.marco.tools;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.marco.trainee.model.Trainee;
import org.marco.trainer.model.Trainer;
import org.marco.trainee.repository.TraineeDao;
import org.marco.trainer.repository.TrainerDao;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UsernameGeneratorTest {

    @Mock
    private TraineeDao traineeDao;

    @Mock
    private TrainerDao trainerDao;

    @InjectMocks
    private UsernameGenerator usernameGenerator;

    @Test
    void generateValidUsername_returnsBaseNameWhenAvailable() {
        //Arrange
        when(traineeDao.findByUsername("Ana.Lopez")).thenReturn(Optional.empty());
        when(trainerDao.findByUsername("Ana.Lopez")).thenReturn(Optional.empty());

        //Act
        String username = usernameGenerator.generateValidUsername("Ana", "Lopez");

        //Assert
        assertEquals("Ana.Lopez", username);
        verify(traineeDao).findByUsername("Ana.Lopez");
        verify(trainerDao).findByUsername("Ana.Lopez");
    }

    @Test
    void generateValidUsername_addsSuffixWhenTraineeUsesBaseName() {
        //Arrange
        Trainee existing = new Trainee();
        when(traineeDao.findByUsername("Ana.Lopez")).thenReturn(Optional.of(existing));
        when(traineeDao.findByUsername("Ana.Lopez1")).thenReturn(Optional.empty());
        when(trainerDao.findByUsername("Ana.Lopez1")).thenReturn(Optional.empty());

        //Act
        String username = usernameGenerator.generateValidUsername("Ana", "Lopez");

        //Assert
        assertEquals("Ana.Lopez1", username);
        verify(traineeDao).findByUsername("Ana.Lopez");
        verify(traineeDao).findByUsername("Ana.Lopez1");
        verify(trainerDao).findByUsername("Ana.Lopez1");
    }

    @Test
    void generateValidUsername_skipsOccupiedSuffixesAcrossBothDaos() {
        //Arrange
        when(traineeDao.findByUsername("Ana.Lopez")).thenReturn(Optional.of(new Trainee()));
        when(traineeDao.findByUsername("Ana.Lopez1")).thenReturn(Optional.empty());
        when(trainerDao.findByUsername("Ana.Lopez1")).thenReturn(Optional.of(new Trainer()));
        when(traineeDao.findByUsername("Ana.Lopez2")).thenReturn(Optional.empty());
        when(trainerDao.findByUsername("Ana.Lopez2")).thenReturn(Optional.empty());

        //Act
        String username = usernameGenerator.generateValidUsername("Ana", "Lopez");

        //Assert
        assertEquals("Ana.Lopez2", username);
        verify(trainerDao).findByUsername("Ana.Lopez2");
    }

    @Test
    void generateValidUsername_addsSuffixWhenTrainerUsesBaseName() {
        //Arrange
        when(traineeDao.findByUsername("Ana.Lopez")).thenReturn(Optional.empty());
        when(trainerDao.findByUsername("Ana.Lopez")).thenReturn(Optional.of(new Trainer()));
        when(traineeDao.findByUsername("Ana.Lopez1")).thenReturn(Optional.empty());
        when(trainerDao.findByUsername("Ana.Lopez1")).thenReturn(Optional.empty());

        //Act
        String username = usernameGenerator.generateValidUsername("Ana", "Lopez");

        //Assert
        assertEquals("Ana.Lopez1", username);
    }
}
