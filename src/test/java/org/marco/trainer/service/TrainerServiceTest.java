package org.marco.trainer.service;

import org.marco.user.dto.CreatedUser;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.CsvSource;
import org.marco.trainer.dto.UpdateTrainerRequest;
import org.marco.exception.EntityNotFoundException;
import org.marco.trainer.model.Trainer;
import org.marco.trainingType.model.TrainingType;
import org.marco.user.model.User;
import org.marco.trainer.repository.TrainerDao;
import org.marco.trainingType.repository.TrainingTypeDao;
import org.marco.user.service.UserService;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TrainerServiceTest {

    private static final String USERNAME = "Ana.Lopez";
    private static final String PASSWORD = "TestPass01";

    @Mock
    private TrainerDao trainerDao;
    @Mock
    private UserService userService;
    @Mock
    private TrainingTypeDao trainingTypeDao;
    @InjectMocks
    private TrainerService trainerService;

    @Test
    void createTrainer_createsAndReturnsTrainer() {
        //Arrange
        User user = new User("Ana", "Lopez", USERNAME, PASSWORD);
        TrainingType specialization = new TrainingType("fitness");
        Trainer saved = existingTrainer();
        when(userService.createUser("Ana", "Lopez")).thenReturn(new CreatedUser(user, "GeneratedPass01"));
        when(trainingTypeDao.findTrainingTypeByName("fitness")).thenReturn(Optional.of(specialization));
        when(trainerDao.createTrainer(any(Trainer.class))).thenReturn(saved);

        //Act
        CreatedUser result = trainerService.createTrainer("Ana", "Lopez", "fitness");

        //Assert
        ArgumentCaptor<Trainer> captor = ArgumentCaptor.forClass(Trainer.class);
        verify(trainerDao).createTrainer(captor.capture());
        Trainer submitted = captor.getValue();
        assertSame(user, submitted.getUser());
        assertSame(specialization, submitted.getSpecialization());
        assertSame(user, result.user());
        assertEquals("GeneratedPass01", result.rawPassword());
    }

    @Test
    void createTrainer_whenSpecializationDoesNotExist_rejectsProfile() {
        //Arrange
        User user = new User("Ana", "Lopez", USERNAME, PASSWORD);
        when(userService.createUser("Ana", "Lopez")).thenReturn(new CreatedUser(user, "GeneratedPass01"));
        when(trainingTypeDao.findTrainingTypeByName("Unknown")).thenReturn(Optional.empty());

        //Act
        Executable create = () -> trainerService.createTrainer("Ana", "Lopez", "Unknown");

        //Assert
        assertThrows(EntityNotFoundException.class, create);
        verifyNoInteractions(trainerDao);
    }

    @Test
    void getTrainer_returnsExistingTrainer() {
        //Arrange
        Trainer trainer = existingTrainer();
        when(trainerDao.findByUsername(USERNAME)).thenReturn(Optional.of(trainer));

        //Act
        Trainer result = trainerService.getTrainer(USERNAME);

        //Assert
        assertSame(trainer, result);
    }

    @Test
    void getTrainer_throwsWhenUsernameDoesNotExist() {
        //Arrange
        when(trainerDao.findByUsername("unknown")).thenReturn(Optional.empty());

        //Act
        Executable get = () -> trainerService.getTrainer("unknown");

        //Assert
        assertThrows(EntityNotFoundException.class, get);
    }

    @Test
    void updateTrainer_updatesProvidedFields() {
        //Arrange
        Trainer trainer = existingTrainer();
        TrainingType specialization = trainer.getSpecialization();
        UpdateTrainerRequest request = new UpdateTrainerRequest("Anabel", "Garcia", new TrainingType("Yoga"), false);
        when(trainerDao.findByUsername(USERNAME)).thenReturn(Optional.of(trainer));

        //Act
        Trainer result = trainerService.updateTrainer(USERNAME, request);

        //Assert
        assertSame(trainer, result);
        assertEquals("Anabel", result.getUser().getFirstName());
        assertEquals("Garcia", result.getUser().getLastName());
        assertEquals(USERNAME, result.getUser().getUsername());
        assertEquals(PASSWORD, result.getUser().getPassword());
        assertSame(specialization, result.getSpecialization());
        assertEquals(false, result.getUser().isActive());
    }

    @Test
    void updateTrainer_throwsWhenUsernameDoesNotExist() {
        //Arrange
        UpdateTrainerRequest request = new UpdateTrainerRequest("Anabel", "Lopez", null, true);
        when(trainerDao.findByUsername("unknown")).thenReturn(Optional.empty());

        //Act
        Executable update = () -> trainerService.updateTrainer("unknown", request);

        //Assert
        assertThrows(EntityNotFoundException.class, update);
    }

    @ParameterizedTest
    @MethodSource("partialUpdates")
    void updateTrainer_appliesNamesFromFullRequest(
            UpdateTrainerRequest request, String expectedFirstName, String expectedLastName) {
        //Arrange
        Trainer trainer = existingTrainer();
        when(trainerDao.findByUsername(USERNAME)).thenReturn(Optional.of(trainer));

        //Act
        Trainer result = trainerService.updateTrainer(USERNAME, request);

        //Assert
        assertSame(trainer, result);
        assertEquals(expectedFirstName, result.getUser().getFirstName());
        assertEquals(expectedLastName, result.getUser().getLastName());
    }

    @Test
    void changePassword_whenValid_updatesUsersPassword() {
        //Arrange
        Trainer trainer = existingTrainer();
        String newPassword = "TestPass02";
        when(trainerDao.findByUsername(USERNAME)).thenReturn(Optional.of(trainer));

        //Act
        Trainer result = trainerService.changePassword(USERNAME, newPassword);

        //Assert
        assertSame(trainer, result);
        assertEquals(newPassword, result.getUser().getPassword());
    }

    @ParameterizedTest
    @NullAndEmptySource
    void changePassword_whenNullOrEmpty_rejectsBeforeLookup(String newPassword) {
        //Arrange
        String username = USERNAME;

        //Act
        Executable change = () -> trainerService.changePassword(username, newPassword);

        //Assert
        assertThrows(IllegalArgumentException.class, change);
        verifyNoInteractions(trainerDao);
    }

    @ParameterizedTest
    @CsvSource({"false, true", "true, false", "true, true", "false, false"})
    void changeActiveStatus_setsRequestedState(boolean initiallyActive, boolean requestedState) {
        //Arrange
        Trainer trainer = existingTrainer();
        trainer.getUser().setActive(initiallyActive);
        when(trainerDao.findByUsername(USERNAME)).thenReturn(Optional.of(trainer));

        //Act
        Trainer result = trainerService.changeActiveStatus(USERNAME, requestedState);

        //Assert
        assertSame(trainer, result);
        assertEquals(requestedState, result.getUser().isActive());
    }

    private static Stream<Arguments> partialUpdates() {
        return Stream.of(
                Arguments.of(new UpdateTrainerRequest("Anabel", "Lopez", null, true), "Anabel", "Lopez"),
                Arguments.of(new UpdateTrainerRequest("Ana", "Garcia", null, true), "Ana", "Garcia"),
                Arguments.of(new UpdateTrainerRequest("Ana", "Lopez", null, true), "Ana", "Lopez")
        );
    }

    private Trainer existingTrainer() {
        return new Trainer(new User("Ana", "Lopez", USERNAME, PASSWORD), new TrainingType("fitness"));
    }
}
