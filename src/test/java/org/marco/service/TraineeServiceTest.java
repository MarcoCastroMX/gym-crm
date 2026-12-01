package org.marco.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.function.Executable;
import org.marco.dto.UpdateTraineeRequest;
import org.marco.exception.EntityNotFoundException;
import org.marco.model.Trainee;
import org.marco.repository.TraineeDao;
import org.marco.tools.IdGenerator;
import org.marco.tools.PasswordGenerator;
import org.marco.tools.UsernameGenerator;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class TraineeServiceTest {
    private static final String USERNAME = "Ana.Lopez1";
    private static final LocalDate BIRTH_DATE = LocalDate.of(2000, 5, 17);

    @Mock
    private TraineeDao traineeDao;

    @Mock
    private UsernameGenerator usernameGenerator;

    @Mock
    private IdGenerator idGenerator;

    @Mock
    private PasswordGenerator passwordGenerator;

    @InjectMocks
    private TraineeService traineeService;

    private Trainee existingTrainee() {
        return new Trainee(42L, "Ana", "Lopez", USERNAME, "TestPass01", BIRTH_DATE, "Guadalajara");
    }

    @Test
    void createTrainee_whenDataIsReceive_returnTrainee(){
        //Arrange
        Trainee saved = existingTrainee();
        when(idGenerator.nextUserId()).thenReturn(42L);
        when(usernameGenerator.generateValidUsername("Ana", "Lopez")).thenReturn(USERNAME);
        when(passwordGenerator.generatePassword()).thenReturn("TestPass01");
        when(traineeDao.createTrainee(any(Trainee.class))).thenReturn(saved);
        ArgumentCaptor<Trainee> captor = ArgumentCaptor.forClass(Trainee.class);

        //Act
        Trainee result = traineeService.createTrainee("Ana", "Lopez", BIRTH_DATE, "Guadalajara");

        //Assert
        verify(traineeDao).createTrainee(captor.capture());
        Trainee submitted = captor.getValue();
        assertEquals(42L, submitted.getId());
        assertEquals("Ana", submitted.getFirstName());
        assertEquals("Lopez", submitted.getLastName());
        assertEquals(USERNAME, submitted.getUsername());
        assertEquals("TestPass01", submitted.getPassword());
        assertEquals(BIRTH_DATE, submitted.getDateOfBirth());
        assertEquals("Guadalajara", submitted.getAddress());
        assertSame(saved, result);
    }

    @Test
    void updateTrainee_whenUsernameExistAndUpdateTraineeRequestIsFull_returnTraineeUpdated(){
        //Arrange
        LocalDate newDate = LocalDate.of(1998, 9, 23);
        UpdateTraineeRequest request = new UpdateTraineeRequest("Elena", "Ruiz", "TestPass02", newDate, "Zapopan");
        when(traineeDao.findByUsername(USERNAME)).thenReturn(Optional.of(existingTrainee()));
        when(traineeDao.updateTrainee(eq(USERNAME), any(Trainee.class))).thenAnswer(call -> call.getArgument(1));

        //Act
        Trainee result = traineeService.updateTrainee(USERNAME, request);

        //Assert
        verify(traineeDao).updateTrainee(eq(USERNAME), same(result));
        assertEquals(42L, result.getId());
        assertEquals(USERNAME, result.getUsername());
        assertEquals("Elena", result.getFirstName());
        assertEquals("Ruiz", result.getLastName());
        assertEquals("TestPass02", result.getPassword());
        assertEquals(newDate, result.getDateOfBirth());
        assertEquals("Zapopan", result.getAddress());
    }
    @Test
    void updateTrainee_whenOnlyAddressIsProvided_preservesOtherFields() {
        //Arrange
        UpdateTraineeRequest request = new UpdateTraineeRequest(null, null, null, null, "Zapopan");
        when(traineeDao.findByUsername(USERNAME)).thenReturn(Optional.of(existingTrainee()));
        when(traineeDao.updateTrainee(eq(USERNAME), any(Trainee.class))).thenAnswer(call -> call.getArgument(1));

        //Act
        Trainee result = traineeService.updateTrainee(USERNAME, request);

        //Assert
        verify(traineeDao).updateTrainee(eq(USERNAME), same(result));
        assertEquals("Zapopan", result.getAddress());
        assertEquals("Ana", result.getFirstName());
        assertEquals("Lopez", result.getLastName());
        assertEquals("TestPass01", result.getPassword());
        assertEquals(BIRTH_DATE, result.getDateOfBirth());
        assertEquals(42L, result.getId());
        assertEquals(USERNAME, result.getUsername());
    }

    @Test
    void updateTrainee_whenUsernameDoesNotExist_throwsEntityNotFoundException(){
        //Arrange
        UpdateTraineeRequest request = new UpdateTraineeRequest(null, null, null, null, "Zapopan");
        when(traineeDao.findByUsername(USERNAME)).thenReturn(Optional.empty());

        //Act
        Executable update = () -> traineeService.updateTrainee(USERNAME, request);

        //Assert
        EntityNotFoundException exception = assertThrowsExactly(EntityNotFoundException.class, update);
        assertEquals("Trainee not found", exception.getMessage());
        verify(traineeDao).findByUsername(USERNAME);
        verify(traineeDao, never()).updateTrainee(any(), any());
    }

    @Test
    void deleteTrainee_whenUsernameExists_traineeIsDeleted(){
        //Arrange
        when(traineeDao.findByUsername(USERNAME)).thenReturn(Optional.of(existingTrainee()));

        //Act
        traineeService.deleteTrainee(USERNAME);

        //Assert
        verify(traineeDao).deleteTrainee(USERNAME);
    }

    @Test
    void deleteTrainee_whenUsernameDoesNotExist_throwsEntityNotFoundException(){
        //Arrange
        when(traineeDao.findByUsername(USERNAME)).thenReturn(Optional.empty());

        //Act
        Executable delete = () -> traineeService.deleteTrainee(USERNAME);

        //Assert
        EntityNotFoundException exception = assertThrowsExactly(EntityNotFoundException.class, delete);
        assertEquals("Trainee not found", exception.getMessage());
        verify(traineeDao).findByUsername(USERNAME);
        verify(traineeDao, never()).deleteTrainee(any());
    }

    @Test
    void getTrainee_whenUsernameExist_returnTrainee(){
        //Arrange
        Trainee expected = existingTrainee();
        when(traineeDao.findByUsername(USERNAME)).thenReturn(Optional.of(expected));

        //Act
        Trainee result = traineeService.getTrainee(USERNAME);

        //Assert
        assertSame(expected, result);
    }

    @Test
    void getTrainee_whenUsernameDoesNotExist_throwsEntityNotFoundException(){
        //Arrange
        when(traineeDao.findByUsername(USERNAME)).thenReturn(Optional.empty());

        //Act
        Executable get = () -> traineeService.getTrainee(USERNAME);

        //Assert
        EntityNotFoundException exception = assertThrowsExactly(EntityNotFoundException.class, get);
        assertEquals("Trainee not found", exception.getMessage());
        verify(traineeDao).findByUsername(USERNAME);
    }
}
