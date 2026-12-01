package org.marco.tools;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.marco.model.Trainee;
import org.marco.model.Trainer;
import org.marco.model.TrainingType;
import org.marco.repository.TraineeDao;
import org.marco.repository.TrainerDao;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.mockito.ArgumentMatchers.anyString;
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
        Trainee existing = new Trainee(1L, "Ana", "Lopez", "Ana.Lopez",
                "password", null, null);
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
    void generateValidUsername_usesDifferentSuffixesForRepeatedNames() {
        //Arrange
        Set<String> occupied = new HashSet<>();
        occupied.add("Ana.Lopez");
        Trainer existing = new Trainer(1L, "Ana", "Lopez", "Ana.Lopez",
                "password", new TrainingType("Fitness"));
        when(traineeDao.findByUsername(anyString())).thenReturn(Optional.empty());
        when(trainerDao.findByUsername(anyString())).thenAnswer(invocation -> {
            String candidate = invocation.getArgument(0);
            return occupied.contains(candidate) ? Optional.of(existing) : Optional.empty();
        });

        //Act
        String first = usernameGenerator.generateValidUsername("Ana", "Lopez");
        occupied.add(first);
        String second = usernameGenerator.generateValidUsername("Ana", "Lopez");

        //Assert
        assertEquals("Ana.Lopez1", first);
        assertEquals("Ana.Lopez2", second);
        assertNotEquals(first, second);
        verify(trainerDao).findByUsername("Ana.Lopez2");
    }
}
