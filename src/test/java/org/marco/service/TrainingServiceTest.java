package org.marco.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.function.Executable;
import org.marco.exception.EntityNotFoundException;
import org.marco.model.Trainee;
import org.marco.model.Trainer;
import org.marco.model.Training;
import org.marco.model.TrainingType;
import org.marco.repository.TraineeDao;
import org.marco.repository.TrainerDao;
import org.marco.repository.TrainingDao;
import org.marco.tools.IdGenerator;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TrainingServiceTest {

    @Mock
    private IdGenerator idGenerator;

    @Mock
    private TraineeDao traineeDao;

    @Mock
    private TrainerDao trainerDao;

    @Mock
    private TrainingDao trainingDao;

    @InjectMocks
    private TrainingService trainingService;

    @Test
    void createTraining_createsAndReturnsTraining() {
        //Arrange
        Trainee trainee = new Trainee(10L, "Ana", "Lopez", "Ana.Lopez",
                "password", null, null);
        Trainer trainer = new Trainer(20L, "Luis", "Perez", "Luis.Perez",
                "password", new TrainingType("Fitness"));
        TrainingType type = new TrainingType("Yoga");
        LocalDate date = LocalDate.of(2026, 12, 2);
        when(traineeDao.findByUsername("Ana.Lopez")).thenReturn(Optional.of(trainee));
        when(trainerDao.findByUsername("Luis.Perez")).thenReturn(Optional.of(trainer));
        when(idGenerator.nextTrainingId()).thenReturn(30L);
        when(trainingDao.createTraining(any(Training.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        //Act
        Training result = trainingService.createTraining(
                "Ana.Lopez", "Luis.Perez", "Morning yoga", type, date, 60);

        //Assert
        ArgumentCaptor<Training> captor = ArgumentCaptor.forClass(Training.class);
        verify(traineeDao).findByUsername("Ana.Lopez");
        verify(trainerDao).findByUsername("Luis.Perez");
        verify(idGenerator).nextTrainingId();
        verify(trainingDao).createTraining(captor.capture());
        Training sentToDao = captor.getValue();
        assertSame(sentToDao, result);
        assertEquals(30L, sentToDao.getId());
        assertEquals(10L, sentToDao.getTraineeId());
        assertEquals(20L, sentToDao.getTrainerId());
        assertEquals("Morning yoga", sentToDao.getName());
        assertSame(type, sentToDao.getType());
        assertEquals(date, sentToDao.getDate());
        assertEquals(60, sentToDao.getDuration());
    }

    @Test
    void createTraining_throwsWhenTraineeDoesNotExist() {
        //Arrange
        Trainer trainer = new Trainer(20L, "Luis", "Perez", "Luis.Perez",
                "password", new TrainingType("Fitness"));
        when(traineeDao.findByUsername("unknown")).thenReturn(Optional.empty());
        when(trainerDao.findByUsername("Luis.Perez")).thenReturn(Optional.of(trainer));
        TrainingType type = new TrainingType("Yoga");
        LocalDate date = LocalDate.of(2026, 12, 2);

        //Act
        Executable action = () -> trainingService.createTraining(
                "unknown", "Luis.Perez", "Morning yoga", type, date, 60);

        //Assert
        EntityNotFoundException exception = assertThrows(EntityNotFoundException.class, action);
        assertEquals("Trainee not found", exception.getMessage());
        verify(traineeDao).findByUsername("unknown");
        verify(trainerDao).findByUsername("Luis.Perez");
        verifyNoInteractions(idGenerator, trainingDao);
    }

    @Test
    void createTraining_throwsWhenTrainerDoesNotExist() {
        //Arrange
        Trainee trainee = new Trainee(10L, "Ana", "Lopez", "Ana.Lopez",
                "password", null, null);
        when(traineeDao.findByUsername("Ana.Lopez")).thenReturn(Optional.of(trainee));
        when(trainerDao.findByUsername("unknown")).thenReturn(Optional.empty());
        TrainingType type = new TrainingType("Yoga");
        LocalDate date = LocalDate.of(2026, 12, 2);

        //Act
        Executable action = () -> trainingService.createTraining(
                "Ana.Lopez", "unknown", "Morning yoga", type, date, 60);

        //Assert
        EntityNotFoundException exception = assertThrows(EntityNotFoundException.class, action);
        assertEquals("Trainer not found", exception.getMessage());
        verify(traineeDao).findByUsername("Ana.Lopez");
        verify(trainerDao).findByUsername("unknown");
        verifyNoInteractions(idGenerator, trainingDao);
    }

    @Test
    void getTraining_returnsExistingTraining() {
        //Arrange
        Training training = new Training(30L, 10L, 20L, "Morning yoga",
                new TrainingType("Yoga"), LocalDate.of(2026, 12, 2), 60);
        when(trainingDao.findById(30L)).thenReturn(Optional.of(training));

        //Act
        Training result = trainingService.getTraining(30L);

        //Assert
        assertSame(training, result);
        verify(trainingDao).findById(30L);
    }

    @Test
    void getTraining_throwsWhenIdDoesNotExist() {
        //Arrange
        when(trainingDao.findById(99L)).thenReturn(Optional.empty());

        //Act
        Executable action = () -> trainingService.getTraining(99L);

        //Assert
        EntityNotFoundException exception = assertThrows(EntityNotFoundException.class, action);
        assertEquals("Training not found", exception.getMessage());
        verify(trainingDao).findById(99L);
    }
}
