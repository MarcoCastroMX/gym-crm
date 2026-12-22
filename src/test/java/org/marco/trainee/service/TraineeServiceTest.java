package org.marco.trainee.service;

import org.marco.user.dto.CreatedUser;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.CsvSource;
import org.marco.trainee.dto.UpdateTraineeRequest;
import org.marco.exception.EntityNotFoundException;
import org.marco.exception.InactiveTrainerException;
import org.marco.trainee.model.Trainee;
import org.marco.trainee2trainer.model.Trainee2Trainer;
import org.marco.trainer.model.Trainer;
import org.marco.user.model.User;
import org.marco.trainee2trainer.repository.Trainee2TrainerDao;
import org.marco.trainee.repository.TraineeDao;
import org.marco.trainer.repository.TrainerDao;
import org.marco.user.service.UserService;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TraineeServiceTest {
    private static final String USERNAME = "Ana.Lopez1";
    private static final String PASSWORD = "TestPass01";
    private static final LocalDate BIRTH_DATE = LocalDate.of(2000, 5, 17);
    private static final String ADDRESS = "Guadalajara";

    @Mock
    private TraineeDao traineeDao;
    @Mock
    private UserService userService;
    @Mock
    private TrainerDao trainerDao;
    @Mock
    private Trainee2TrainerDao trainee2TrainerDao;
    @InjectMocks
    private TraineeService traineeService;

    @Test
    void createTrainee_persistsProfileWithCreatedUserAndReturnsDaoResult() {
        //Arrange
        User user = new User("Ana", "Lopez", USERNAME, PASSWORD);
        Trainee saved = existingTrainee();
        when(userService.createUser("Ana", "Lopez")).thenReturn(new CreatedUser(user, "GeneratedPass01"));
        when(traineeDao.createTrainee(any(Trainee.class))).thenReturn(saved);

        //Act
        CreatedUser result = traineeService.createTrainee("Ana", "Lopez", BIRTH_DATE, ADDRESS);

        //Assert
        ArgumentCaptor<Trainee> captor = ArgumentCaptor.forClass(Trainee.class);
        verify(traineeDao).createTrainee(captor.capture());
        Trainee submitted = captor.getValue();
        assertSame(user, submitted.getUser());
        assertEquals(BIRTH_DATE, submitted.getDateOfBirth());
        assertEquals(ADDRESS, submitted.getAddress());
        assertSame(user, result.user());
        assertEquals("GeneratedPass01", result.rawPassword());
    }

    @Test
    void updateTrainee_whenAllFieldsAreProvided_updatesExistingProfile() {
        //Arrange
        Trainee trainee = existingTrainee();
        LocalDate newDate = LocalDate.of(1998, 9, 23);
        UpdateTraineeRequest request = new UpdateTraineeRequest("Elena", "Ruiz", newDate, "Zapopan", false);
        when(traineeDao.findByUsername(USERNAME)).thenReturn(Optional.of(trainee));

        //Act
        Trainee result = traineeService.updateTrainee(USERNAME, request);

        //Assert
        assertSame(trainee, result);
        assertEquals("Elena", result.getUser().getFirstName());
        assertEquals("Ruiz", result.getUser().getLastName());
        assertEquals(false, result.getUser().isActive());
        assertEquals(newDate, result.getDateOfBirth());
        assertEquals("Zapopan", result.getAddress());
        assertEquals(USERNAME, result.getUser().getUsername());
        assertEquals(PASSWORD, result.getUser().getPassword());
    }

    @Test
    void updateTrainee_whenOnlyAddressIsProvided_preservesOtherFields() {
        //Arrange
        Trainee trainee = existingTrainee();
        UpdateTraineeRequest request = new UpdateTraineeRequest("Ana", "Lopez", null, "Zapopan", true);
        when(traineeDao.findByUsername(USERNAME)).thenReturn(Optional.of(trainee));

        //Act
        Trainee result = traineeService.updateTrainee(USERNAME, request);

        //Assert
        assertSame(trainee, result);
        assertEquals("Zapopan", result.getAddress());
        assertEquals("Ana", result.getUser().getFirstName());
        assertEquals("Lopez", result.getUser().getLastName());
        assertEquals(BIRTH_DATE, result.getDateOfBirth());
        assertEquals(true, result.getUser().isActive());
        assertEquals(USERNAME, result.getUser().getUsername());
        assertEquals(PASSWORD, result.getUser().getPassword());
    }

    @Test
    void updateTrainee_whenUsernameDoesNotExist_throwsEntityNotFoundException() {
        //Arrange
        UpdateTraineeRequest request = new UpdateTraineeRequest("Ana", "Lopez", null, "Zapopan", true);
        when(traineeDao.findByUsername(USERNAME)).thenReturn(Optional.empty());

        //Act
        Executable update = () -> traineeService.updateTrainee(USERNAME, request);

        //Assert
        assertThrows(EntityNotFoundException.class, update);
    }

    @Test
    void changePassword_whenValid_updatesUsersPassword() {
        //Arrange
        Trainee trainee = existingTrainee();
        String newPassword = "TestPass02";
        when(traineeDao.findByUsername(USERNAME)).thenReturn(Optional.of(trainee));

        //Act
        Trainee result = traineeService.changePassword(USERNAME, newPassword);

        //Assert
        assertSame(trainee, result);
        assertEquals(newPassword, result.getUser().getPassword());
    }

    @ParameterizedTest
    @NullAndEmptySource
    void changePassword_whenNullOrEmpty_rejectsBeforeLookup(String newPassword) {
        //Arrange
        String username = USERNAME;

        //Act
        Executable change = () -> traineeService.changePassword(username, newPassword);

        //Assert
        assertThrows(IllegalArgumentException.class, change);
        verifyNoInteractions(traineeDao);
    }

    @ParameterizedTest
    @CsvSource({"false, true", "true, false", "true, true", "false, false"})
    void changeActiveStatus_setsRequestedState(boolean initiallyActive, boolean requestedState) {
        //Arrange
        Trainee trainee = existingTrainee();
        trainee.getUser().setActive(initiallyActive);
        when(traineeDao.findByUsername(USERNAME)).thenReturn(Optional.of(trainee));

        //Act
        Trainee result = traineeService.changeActiveStatus(USERNAME, requestedState);

        //Assert
        assertSame(trainee, result);
        assertEquals(requestedState, result.getUser().isActive());
    }

    @Test
    void deleteTrainee_whenUsernameExists_deletesAssignmentsBeforeTrainee() {
        //Arrange
        Trainee trainee = existingTrainee();
        Trainee2Trainer first = new Trainee2Trainer(trainee, new Trainer());
        Trainee2Trainer second = new Trainee2Trainer(trainee, new Trainer());
        when(traineeDao.findByUsername(USERNAME)).thenReturn(Optional.of(trainee));
        when(trainee2TrainerDao.findAllRelationshipsFromTrainee(trainee)).thenReturn(List.of(first, second));

        //Act
        traineeService.deleteTrainee(USERNAME);

        //Assert
        InOrder order = inOrder(trainee2TrainerDao, traineeDao);
        order.verify(trainee2TrainerDao).deleteTrainee2Trainer(first);
        order.verify(trainee2TrainerDao).deleteTrainee2Trainer(second);
        order.verify(traineeDao).deleteTrainee(trainee);
    }

    @Test
    void deleteTrainee_whenUsernameDoesNotExist_leavesAssignmentsUntouched() {
        //Arrange
        when(traineeDao.findByUsername(USERNAME)).thenReturn(Optional.empty());

        //Act
        Executable delete = () -> traineeService.deleteTrainee(USERNAME);

        //Assert
        assertThrows(EntityNotFoundException.class, delete);
        verify(traineeDao, never()).deleteTrainee(any());
        verifyNoInteractions(trainee2TrainerDao);
    }

    @Test
    void getTrainee_whenUsernameExists_returnsTrainee() {
        //Arrange
        Trainee expected = existingTrainee();
        when(traineeDao.findByUsername(USERNAME)).thenReturn(Optional.of(expected));

        //Act
        Trainee result = traineeService.getTrainee(USERNAME);

        //Assert
        assertSame(expected, result);
    }

    @Test
    void getTrainee_whenUsernameDoesNotExist_throwsEntityNotFoundException() {
        //Arrange
        when(traineeDao.findByUsername(USERNAME)).thenReturn(Optional.empty());

        //Act
        Executable get = () -> traineeService.getTrainee(USERNAME);

        //Assert
        assertThrows(EntityNotFoundException.class, get);
    }

    @Test
    void getAvailableTrainers_excludesAssignedTrainerById() {
        //Arrange
        Trainee trainee = existingTrainee();
        Trainer assigned = mock(Trainer.class);
        Trainer sameIdFromAnotherLookup = mock(Trainer.class);
        Trainer available = mock(Trainer.class);
        when(assigned.getId()).thenReturn(7L);
        when(sameIdFromAnotherLookup.getId()).thenReturn(7L);
        when(available.getId()).thenReturn(8L);
        when(traineeDao.findByUsername(USERNAME)).thenReturn(Optional.of(trainee));
        when(trainerDao.getAllActiveTrainers())
                .thenReturn(new ArrayList<>(List.of(sameIdFromAnotherLookup, available)));
        when(trainee2TrainerDao.findAllRelationshipsFromTrainee(trainee))
                .thenReturn(List.of(new Trainee2Trainer(trainee, assigned)));

        //Act
        List<Trainer> result = traineeService.getAvailableTrainers(USERNAME);

        //Assert
        assertEquals(List.of(available), result);
    }

    @Test
    void getAvailableTrainers_filtersAnImmutableDaoList() {
        //Arrange
        Trainee trainee = existingTrainee();
        Trainer assigned = mock(Trainer.class);
        Trainer available = mock(Trainer.class);
        when(assigned.getId()).thenReturn(7L);
        when(available.getId()).thenReturn(8L);
        when(traineeDao.findByUsername(USERNAME)).thenReturn(Optional.of(trainee));
        when(trainerDao.getAllActiveTrainers()).thenReturn(List.of(assigned, available));
        when(trainee2TrainerDao.findAllRelationshipsFromTrainee(trainee))
                .thenReturn(List.of(new Trainee2Trainer(trainee, assigned)));

        //Act
        List<Trainer> result = traineeService.getAvailableTrainers(USERNAME);

        //Assert
        assertEquals(List.of(available), result);
    }

    @Test
    void updateTrainersList_whenAssignmentsMatch_skipsWrites() {
        //Arrange
        Trainee trainee = existingTrainee();
        Trainer first = trainerWithUsername("Trainer.A");
        Trainer second = trainerWithUsername("Trainer.B");
        when(traineeDao.findByUsername(USERNAME)).thenReturn(Optional.of(trainee));
        when(trainerDao.findByUsername("Trainer.A")).thenReturn(Optional.of(first));
        when(trainerDao.findByUsername("Trainer.B")).thenReturn(Optional.of(second));
        when(trainee2TrainerDao.findAllRelationshipsFromTrainee(trainee))
                .thenReturn(List.of(new Trainee2Trainer(trainee, first), new Trainee2Trainer(trainee, second)));

        //Act
        List<Trainer> result = traineeService.updateTrainersList(USERNAME, List.of("Trainer.A", "Trainer.B"));

        //Assert
        assertEquals(List.of(first, second), result);
        verify(trainee2TrainerDao, never()).createTrainee2Trainer(any());
        verify(trainee2TrainerDao, never()).deleteTrainee2Trainer(any());
    }

    @Test
    void updateTrainersList_removesStaleAssignmentAndAddsNewTrainerOnce() {
        //Arrange
        Trainee trainee = existingTrainee();
        Trainer removed = trainerWithUsername("Trainer.A");
        Trainer retained = trainerWithUsername("Trainer.B");
        Trainer added = trainerWithUsername("Trainer.C");
        Trainee2Trainer removedAssignment = new Trainee2Trainer(trainee, removed);
        Trainee2Trainer retainedAssignment = new Trainee2Trainer(trainee, retained);
        when(traineeDao.findByUsername(USERNAME)).thenReturn(Optional.of(trainee));
        when(trainerDao.findByUsername("Trainer.B")).thenReturn(Optional.of(retained));
        when(trainerDao.findByUsername("Trainer.C")).thenReturn(Optional.of(added));
        when(trainee2TrainerDao.findAllRelationshipsFromTrainee(trainee))
                .thenReturn(List.of(removedAssignment, retainedAssignment));

        //Act
        List<Trainer> result = traineeService.updateTrainersList(USERNAME, List.of("Trainer.B", "Trainer.C", "Trainer.C"));

        //Assert
        assertEquals(List.of(retained, added), result);
        verify(trainee2TrainerDao).deleteTrainee2Trainer(removedAssignment);
        verify(trainee2TrainerDao, never()).deleteTrainee2Trainer(retainedAssignment);
        ArgumentCaptor<Trainee2Trainer> captor = ArgumentCaptor.forClass(Trainee2Trainer.class);
        verify(trainee2TrainerDao).createTrainee2Trainer(captor.capture());
        assertSame(trainee, captor.getValue().getTrainee());
        assertSame(added, captor.getValue().getTrainer());
    }

    @Test
    void updateTrainersList_whenEmpty_removesAllAssignments() {
        //Arrange
        Trainee trainee = existingTrainee();
        Trainee2Trainer first = new Trainee2Trainer(trainee, new Trainer());
        Trainee2Trainer second = new Trainee2Trainer(trainee, new Trainer());
        when(traineeDao.findByUsername(USERNAME)).thenReturn(Optional.of(trainee));
        when(trainee2TrainerDao.findAllRelationshipsFromTrainee(trainee)).thenReturn(List.of(first, second));

        //Act
        List<Trainer> result = traineeService.updateTrainersList(USERNAME, List.of());

        //Assert
        assertEquals(List.of(), result);
        verify(trainee2TrainerDao).deleteTrainee2Trainer(first);
        verify(trainee2TrainerDao).deleteTrainee2Trainer(second);
        verify(trainee2TrainerDao, never()).createTrainee2Trainer(any());
    }

    @Test
    void updateTrainersList_whenNull_rejectsBeforeLookup() {
        //Arrange
        List<String> requestedTrainers = null;

        //Act
        Executable update = () -> traineeService.updateTrainersList(USERNAME, requestedTrainers);

        //Assert
        assertThrows(IllegalArgumentException.class, update);
        verifyNoInteractions(traineeDao, trainerDao, trainee2TrainerDao);
    }

    @Test
    void updateTrainersList_whenTrainerDoesNotExist_leavesAssignmentsUntouched() {
        //Arrange
        Trainee trainee = existingTrainee();
        Trainer valid = trainerWithUsername("Trainer.Valid");
        when(traineeDao.findByUsername(USERNAME)).thenReturn(Optional.of(trainee));
        when(trainerDao.findByUsername("Trainer.Valid")).thenReturn(Optional.of(valid));
        when(trainerDao.findByUsername("Trainer.Missing")).thenReturn(Optional.empty());

        //Act
        Executable update = () -> traineeService.updateTrainersList(USERNAME, List.of("Trainer.Valid", "Trainer.Missing"));

        //Assert
        assertThrows(EntityNotFoundException.class, update);
        verify(trainee2TrainerDao, never()).createTrainee2Trainer(any());
        verify(trainee2TrainerDao, never()).deleteTrainee2Trainer(any());
    }

    @Test
    void updateTrainersList_whenTrainerIsInactive_leavesAssignmentsUntouched() {
        Trainee trainee = existingTrainee();
        Trainer active = trainerWithUsername("Trainer.Active");
        Trainer inactive = trainerWithUsername("Trainer.Inactive");
        inactive.getUser().setActive(false);
        when(traineeDao.findByUsername(USERNAME)).thenReturn(Optional.of(trainee));
        when(trainerDao.findByUsername("Trainer.Active")).thenReturn(Optional.of(active));
        when(trainerDao.findByUsername("Trainer.Inactive")).thenReturn(Optional.of(inactive));

        assertThrows(InactiveTrainerException.class, () ->
                traineeService.updateTrainersList(USERNAME, List.of("Trainer.Active", "Trainer.Inactive")));

        verifyNoInteractions(trainee2TrainerDao);
    }

    private Trainee existingTrainee() {
        return new Trainee(new User("Ana", "Lopez", USERNAME, PASSWORD), BIRTH_DATE, ADDRESS);
    }

    private Trainer trainerWithUsername(String username) {
        Trainer trainer = new Trainer();
        trainer.setUser(new User("Test", "Trainer", username, PASSWORD));
        return trainer;
    }
}
