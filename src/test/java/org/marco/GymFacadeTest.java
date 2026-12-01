package org.marco;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.marco.dto.UpdateTraineeRequest;
import org.marco.dto.UpdateTrainerRequest;
import org.marco.model.Trainee;
import org.marco.model.Trainer;
import org.marco.model.Training;
import org.marco.model.TrainingType;
import org.marco.service.TraineeService;
import org.marco.service.TrainerService;
import org.marco.service.TrainingService;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GymFacadeTest {

    @Mock
    private TraineeService traineeService;

    @Mock
    private TrainerService trainerService;

    @Mock
    private TrainingService trainingService;

    @InjectMocks
    private GymFacade gymFacade;

    @Test
    void createTrainee_convertsDateAndReturnsServiceResult() {
        //Arrange
        Trainee trainee = new Trainee(1L, "Ana", "Lopez", "Ana.Lopez",
                "password", LocalDate.of(2000, 5, 12), "Mexico City");
        when(traineeService.createTrainee("Ana", "Lopez",
                LocalDate.of(2000, 5, 12), "Mexico City")).thenReturn(trainee);

        //Act
        Trainee result = gymFacade.createTrainee("Ana", "Lopez", "2000-05-12", "Mexico City");

        //Assert
        assertSame(trainee, result);
        verify(traineeService).createTrainee("Ana", "Lopez",
                LocalDate.of(2000, 5, 12), "Mexico City");
    }

    @Test
    void updateTrainee_delegatesAndReturnsServiceResult() {
        //Arrange
        UpdateTraineeRequest request = new UpdateTraineeRequest(
                "Anabel", null, null, null, null);
        Trainee trainee = new Trainee(1L, "Anabel", "Lopez", "Ana.Lopez",
                "password", null, null);
        when(traineeService.updateTrainee("Ana.Lopez", request)).thenReturn(trainee);

        //Act
        Trainee result = gymFacade.updateTrainee("Ana.Lopez", request);

        //Assert
        assertSame(trainee, result);
        verify(traineeService).updateTrainee("Ana.Lopez", request);
    }

    @Test
    void deleteTrainee_delegatesToService() {
        //Arrange
        String username = "Ana.Lopez";

        //Act
        gymFacade.deleteTrainee(username);

        //Assert
        verify(traineeService).deleteTrainee(username);
    }

    @Test
    void getTrainee_returnsServiceResult() {
        //Arrange
        Trainee trainee = new Trainee(1L, "Ana", "Lopez", "Ana.Lopez",
                "password", null, null);
        when(traineeService.getTrainee("Ana.Lopez")).thenReturn(trainee);

        //Act
        Trainee result = gymFacade.getTrainee("Ana.Lopez");

        //Assert
        assertSame(trainee, result);
        verify(traineeService).getTrainee("Ana.Lopez");
    }

    @Test
    void createTrainer_convertsSpecializationAndReturnsServiceResult() {
        //Arrange
        Trainer trainer = new Trainer(2L, "Luis", "Perez", "Luis.Perez",
                "password", new TrainingType("Fitness"));
        when(trainerService.createTrainer(eq("Luis"), eq("Perez"),
                any(TrainingType.class))).thenReturn(trainer);

        //Act
        Trainer result = gymFacade.createTrainer("Luis", "Perez", "Fitness");

        //Assert
        ArgumentCaptor<TrainingType> captor = ArgumentCaptor.forClass(TrainingType.class);
        verify(trainerService).createTrainer(eq("Luis"), eq("Perez"), captor.capture());
        assertSame(trainer, result);
        assertEquals("Fitness", captor.getValue().getName());
    }

    @Test
    void updateTrainer_delegatesAndReturnsServiceResult() {
        //Arrange
        UpdateTrainerRequest request = new UpdateTrainerRequest(
                "Luis", null, null, null);
        Trainer trainer = new Trainer(2L, "Luis", "Perez", "Luis.Perez",
                "password", new TrainingType("Fitness"));
        when(trainerService.updateTrainer("Luis.Perez", request)).thenReturn(trainer);

        //Act
        Trainer result = gymFacade.updateTrainer("Luis.Perez", request);

        //Assert
        assertSame(trainer, result);
        verify(trainerService).updateTrainer("Luis.Perez", request);
    }

    @Test
    void getTrainer_returnsServiceResult() {
        //Arrange
        Trainer trainer = new Trainer(2L, "Luis", "Perez", "Luis.Perez",
                "password", new TrainingType("Fitness"));
        when(trainerService.getTrainer("Luis.Perez")).thenReturn(trainer);

        //Act
        Trainer result = gymFacade.getTrainer("Luis.Perez");

        //Assert
        assertSame(trainer, result);
        verify(trainerService).getTrainer("Luis.Perez");
    }

    @Test
    void createTraining_convertsTypeAndDateAndReturnsServiceResult() {
        //Arrange
        LocalDate date = LocalDate.of(2026, 12, 2);
        Training training = new Training(3L, 1L, 2L, "Morning yoga",
                new TrainingType("Yoga"), date, 60);
        when(trainingService.createTraining(eq("Ana.Lopez"), eq("Luis.Perez"),
                eq("Morning yoga"), any(TrainingType.class), eq(date), eq(60)))
                .thenReturn(training);

        //Act
        Training result = gymFacade.createTraining(
                "Ana.Lopez", "Luis.Perez", "Morning yoga", "Yoga", "2026-12-02", 60);

        //Assert
        ArgumentCaptor<TrainingType> typeCaptor = ArgumentCaptor.forClass(TrainingType.class);
        verify(trainingService).createTraining(eq("Ana.Lopez"), eq("Luis.Perez"),
                eq("Morning yoga"), typeCaptor.capture(), eq(date), eq(60));
        assertSame(training, result);
        assertEquals("Yoga", typeCaptor.getValue().getName());
    }

    @Test
    void getTraining_returnsServiceResult() {
        //Arrange
        Training training = new Training(3L, 1L, 2L, "Morning yoga",
                new TrainingType("Yoga"), LocalDate.of(2026, 12, 2), 60);
        when(trainingService.getTraining(3L)).thenReturn(training);

        //Act
        Training result = gymFacade.getTraining(3L);

        //Assert
        assertSame(training, result);
        verify(trainingService).getTraining(3L);
    }
}
