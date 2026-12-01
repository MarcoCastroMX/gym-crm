package org.marco.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.api.extension.ExtendWith;
import org.marco.dto.UpdateTrainerRequest;
import org.marco.exception.EntityNotFoundException;
import org.marco.model.Trainer;
import org.marco.model.TrainingType;
import org.marco.repository.TrainerDao;
import org.marco.tools.IdGenerator;
import org.marco.tools.PasswordGenerator;
import org.marco.tools.UsernameGenerator;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TrainerServiceTest {

    @Mock
    private TrainerDao trainerDao;

    @Mock
    private UsernameGenerator usernameGenerator;

    @Mock
    private IdGenerator idGenerator;

    @Mock
    private PasswordGenerator passwordGenerator;

    @InjectMocks
    private TrainerService trainerService;

    @Test
    void createTrainer_createsAndReturnsTrainer() {
        //Arrange
        TrainingType specialization = new TrainingType("Fitness");
        when(idGenerator.nextUserId()).thenReturn(1L);
        when(usernameGenerator.generateValidUsername("Ana", "Lopez"))
                .thenReturn("Ana.Lopez");
        when(passwordGenerator.generatePassword()).thenReturn("secret123");
        when(trainerDao.createTrainer(any(Trainer.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        //Act
        Trainer result = trainerService.createTrainer("Ana", "Lopez", specialization);

        //Assert
        ArgumentCaptor<Trainer> captor = ArgumentCaptor.forClass(Trainer.class);
        verify(trainerDao).createTrainer(captor.capture());
        Trainer sentToDao = captor.getValue();
        assertSame(sentToDao, result);
        assertEquals(1L, sentToDao.getId());
        assertEquals("Ana", sentToDao.getFirstName());
        assertEquals("Lopez", sentToDao.getLastName());
        assertEquals("Ana.Lopez", sentToDao.getUsername());
        assertEquals("secret123", sentToDao.getPassword());
        assertSame(specialization, sentToDao.getSpecialization());
    }

    @Test
    void getTrainer_returnsExistingTrainer() {
        //Arrange
        Trainer trainer = new Trainer(1L, "Ana", "Lopez", "Ana.Lopez",
                "secret123", new TrainingType("Fitness"));
        when(trainerDao.findByUsername("Ana.Lopez")).thenReturn(Optional.of(trainer));

        //Act
        Trainer result = trainerService.getTrainer("Ana.Lopez");

        //Assert
        assertSame(trainer, result);
        verify(trainerDao).findByUsername("Ana.Lopez");
    }

    @Test
    void getTrainer_throwsWhenUsernameDoesNotExist() {
        //Arrange
        when(trainerDao.findByUsername("unknown")).thenReturn(Optional.empty());

        //Act
        Executable action = () -> trainerService.getTrainer("unknown");

        //Assert
        EntityNotFoundException exception = assertThrows(EntityNotFoundException.class, action);
        assertEquals("Trainer not found", exception.getMessage());
        verify(trainerDao).findByUsername("unknown");
    }

    @Test
    void updateTrainer_updatesProvidedFields() {
        //Arrange
        TrainingType newSpecialization = new TrainingType("Yoga");
        Trainer trainer = new Trainer(1L, "Ana", "Lopez", "Ana.Lopez",
                "oldPassword", new TrainingType("Fitness"));
        UpdateTrainerRequest request = new UpdateTrainerRequest(
                "Anabel", "Garcia", "newPassword", newSpecialization);
        when(trainerDao.findByUsername("Ana.Lopez")).thenReturn(Optional.of(trainer));
        when(trainerDao.updateTrainer(eq("Ana.Lopez"), any(Trainer.class)))
                .thenAnswer(invocation -> invocation.getArgument(1));

        //Act
        Trainer result = trainerService.updateTrainer("Ana.Lopez", request);

        //Assert
        ArgumentCaptor<Trainer> captor = ArgumentCaptor.forClass(Trainer.class);
        verify(trainerDao).updateTrainer(eq("Ana.Lopez"), captor.capture());
        assertSame(captor.getValue(), result);
        assertEquals("Anabel", result.getFirstName());
        assertEquals("Garcia", result.getLastName());
        assertEquals("newPassword", result.getPassword());
        assertSame(newSpecialization, result.getSpecialization());
        assertEquals("Ana.Lopez", result.getUsername());
    }

    @Test
    void updateTrainer_throwsWhenUsernameDoesNotExist() {
        //Arrange
        UpdateTrainerRequest request = new UpdateTrainerRequest("Anabel", null, null, null);
        when(trainerDao.findByUsername("unknown")).thenReturn(Optional.empty());

        //Act
        Executable action = () -> trainerService.updateTrainer("unknown", request);

        //Assert
        EntityNotFoundException exception = assertThrows(EntityNotFoundException.class, action);
        assertEquals("Trainer not found", exception.getMessage());
        verify(trainerDao).findByUsername("unknown");
        verify(trainerDao, never()).updateTrainer(any(), any(Trainer.class));
    }

    @Test
    void updateTrainer_preservesFieldsWhenRequestValuesAreNull() {
        //Arrange
        TrainingType specialization = new TrainingType("Fitness");
        Trainer trainer = new Trainer(1L, "Ana", "Lopez", "Ana.Lopez",
                "secret123", specialization);
        UpdateTrainerRequest request = new UpdateTrainerRequest(null, null, null, null);
        when(trainerDao.findByUsername("Ana.Lopez")).thenReturn(Optional.of(trainer));
        when(trainerDao.updateTrainer(eq("Ana.Lopez"), any(Trainer.class)))
                .thenAnswer(invocation -> invocation.getArgument(1));

        //Act
        Trainer result = trainerService.updateTrainer("Ana.Lopez", request);

        //Assert
        assertSame(trainer, result);
        assertEquals("Ana", result.getFirstName());
        assertEquals("Lopez", result.getLastName());
        assertEquals("secret123", result.getPassword());
        assertSame(specialization, result.getSpecialization());
        verify(trainerDao).updateTrainer("Ana.Lopez", trainer);
    }
}
