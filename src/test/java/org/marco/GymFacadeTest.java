package org.marco;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.function.Executable;
import org.marco.auth.AuthenticationService;
import org.marco.trainee.dto.UpdateTraineeRequest;
import org.marco.trainee.model.Trainee;
import org.marco.trainer.dto.UpdateTrainerRequest;
import org.marco.exception.AuthenticationException;
import org.marco.trainee.service.TraineeService;
import org.marco.trainer.model.Trainer;
import org.marco.trainer.service.TrainerService;
import org.marco.training.model.Training;
import org.marco.training.service.TrainingService;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GymFacadeTest {
    private static final String USERNAME = "Test.Operator";
    private static final String PASSWORD = "test-pass1";

    @Mock private AuthenticationService auth;
    @Mock private TraineeService traineeService;
    @Mock private TrainerService trainerService;
    @Mock private TrainingService trainingService;
    @InjectMocks private GymFacade gymFacade;

    @Test
    void createTrainee_convertsDateAndReturnsServiceResult() {
        //Arrange
        Trainee trainee = new Trainee();
        LocalDate date = LocalDate.of(2000, 5, 12);
        when(traineeService.createTrainee("Ana", "Lopez", date, "Mexico City")).thenReturn(trainee);

        //Act
        Trainee result = gymFacade.createTrainee("Ana", "Lopez", "2000-05-12", "Mexico City");

        //Assert
        assertSame(trainee, result);
        verify(traineeService).createTrainee("Ana", "Lopez", date, "Mexico City");
        verifyNoInteractions(auth);
    }

    @Test
    void createTrainee_allowsMissingOptionalDateAndAddress() {
        //Arrange
        Trainee trainee = new Trainee();
        when(traineeService.createTrainee("Ana", "Lopez", null, null)).thenReturn(trainee);

        //Act
        Trainee result = gymFacade.createTrainee("Ana", "Lopez", null, null);

        //Assert
        assertSame(trainee, result);
        verify(traineeService).createTrainee("Ana", "Lopez", null, null);
        verifyNoInteractions(auth);
    }

    @Test
    void updateTrainee_delegatesAndReturnsServiceResult() {
        //Arrange
        UpdateTraineeRequest request = new UpdateTraineeRequest("Anabel", null, null, null);
        Trainee trainee = new Trainee();
        when(auth.authorize(USERNAME, PASSWORD)).thenReturn(true);
        when(traineeService.updateTrainee("Ana.Lopez", request)).thenReturn(trainee);

        //Act
        Trainee result = gymFacade.updateTrainee(USERNAME, PASSWORD, "Ana.Lopez", request);

        //Assert
        assertSame(trainee, result);
        verify(auth).authorize(USERNAME, PASSWORD);
        verify(traineeService).updateTrainee("Ana.Lopez", request);
    }

    @Test
    void changePasswordOfTrainee_authorizesAndDelegates() {
        //Arrange
        Trainee trainee = new Trainee();
        when(auth.authorize(USERNAME, PASSWORD)).thenReturn(true);
        when(traineeService.changePassword("Ana.Lopez", "NewPass01")).thenReturn(trainee);

        //Act
        Trainee result = gymFacade.changePasswordOfTrainee(USERNAME, PASSWORD, "Ana.Lopez", "NewPass01");

        //Assert
        assertSame(trainee, result);
        verify(auth).authorize(USERNAME, PASSWORD);
        verify(traineeService).changePassword("Ana.Lopez", "NewPass01");
    }

    @Test
    void changeActiveStatusOfTrainee_authorizesAndDelegates() {
        //Arrange
        Trainee trainee = new Trainee();
        when(auth.authorize(USERNAME, PASSWORD)).thenReturn(true);
        when(traineeService.changeActiveStatus("Ana.Lopez")).thenReturn(trainee);

        //Act
        Trainee result = gymFacade.changeActiveStatusOfTrainee(USERNAME, PASSWORD, "Ana.Lopez");

        //Assert
        assertSame(trainee, result);
        verify(auth).authorize(USERNAME, PASSWORD);
        verify(traineeService).changeActiveStatus("Ana.Lopez");
    }

    @Test
    void deleteTrainee_delegatesToService() {
        //Arrange
        when(auth.authorize(USERNAME, PASSWORD)).thenReturn(true);

        //Act
        gymFacade.deleteTrainee(USERNAME, PASSWORD, "Ana.Lopez");

        //Assert
        verify(auth).authorize(USERNAME, PASSWORD);
        verify(traineeService).deleteTrainee("Ana.Lopez");
    }

    @Test
    void getTrainee_returnsServiceResult() {
        //Arrange
        Trainee trainee = new Trainee();
        when(auth.authorize(USERNAME, PASSWORD)).thenReturn(true);
        when(traineeService.getTrainee("Ana.Lopez")).thenReturn(trainee);

        //Act
        Trainee result = gymFacade.getTrainee(USERNAME, PASSWORD, "Ana.Lopez");

        //Assert
        assertSame(trainee, result);
        verify(auth).authorize(USERNAME, PASSWORD);
        verify(traineeService).getTrainee("Ana.Lopez");
    }

    @Test
    void createTrainer_delegatesSpecializationAndReturnsServiceResult() {
        //Arrange
        Trainer trainer = new Trainer();
        when(trainerService.createTrainer("Luis", "Perez", "Fitness")).thenReturn(trainer);

        //Act
        Trainer result = gymFacade.createTrainer("Luis", "Perez", "Fitness");

        //Assert
        assertSame(trainer, result);
        verify(trainerService).createTrainer("Luis", "Perez", "Fitness");
        verifyNoInteractions(auth);
    }

    @Test
    void updateTrainer_delegatesAndReturnsServiceResult() {
        //Arrange
        UpdateTrainerRequest request = new UpdateTrainerRequest("Luis", null);
        Trainer trainer = new Trainer();
        when(auth.authorize(USERNAME, PASSWORD)).thenReturn(true);
        when(trainerService.updateTrainer("Luis.Perez", request)).thenReturn(trainer);

        //Act
        Trainer result = gymFacade.updateTrainer(USERNAME, PASSWORD, "Luis.Perez", request);

        //Assert
        assertSame(trainer, result);
        verify(auth).authorize(USERNAME, PASSWORD);
        verify(trainerService).updateTrainer("Luis.Perez", request);
    }

    @Test
    void changePasswordOfTrainer_authorizesAndDelegates() {
        //Arrange
        Trainer trainer = new Trainer();
        when(auth.authorize(USERNAME, PASSWORD)).thenReturn(true);
        when(trainerService.changePassword("Luis.Perez", "NewPass01")).thenReturn(trainer);

        //Act
        Trainer result = gymFacade.changePasswordOfTrainer(USERNAME, PASSWORD, "Luis.Perez", "NewPass01");

        //Assert
        assertSame(trainer, result);
        verify(auth).authorize(USERNAME, PASSWORD);
        verify(trainerService).changePassword("Luis.Perez", "NewPass01");
    }

    @Test
    void changeActiveStatusOfTrainer_authorizesAndDelegates() {
        //Arrange
        Trainer trainer = new Trainer();
        when(auth.authorize(USERNAME, PASSWORD)).thenReturn(true);
        when(trainerService.changeActiveStatus("Luis.Perez")).thenReturn(trainer);

        //Act
        Trainer result = gymFacade.changeActiveStatusOfTrainer(USERNAME, PASSWORD, "Luis.Perez");

        //Assert
        assertSame(trainer, result);
        verify(auth).authorize(USERNAME, PASSWORD);
        verify(trainerService).changeActiveStatus("Luis.Perez");
    }

    @Test
    void getTrainer_returnsServiceResult() {
        //Arrange
        Trainer trainer = new Trainer();
        when(auth.authorize(USERNAME, PASSWORD)).thenReturn(true);
        when(trainerService.getTrainer("Luis.Perez")).thenReturn(trainer);

        //Act
        Trainer result = gymFacade.getTrainer(USERNAME, PASSWORD, "Luis.Perez");

        //Assert
        assertSame(trainer, result);
        verify(auth).authorize(USERNAME, PASSWORD);
        verify(trainerService).getTrainer("Luis.Perez");
    }

    @Test
    void getAvailableTrainers_delegatesAndReturnsList() {
        //Arrange
        List<Trainer> trainers = List.of(new Trainer());
        when(auth.authorize(USERNAME, PASSWORD)).thenReturn(true);
        when(traineeService.getAvailableTrainers("Ana.Lopez")).thenReturn(trainers);

        //Act
        List<Trainer> result = gymFacade.getAvailableTrainers(USERNAME, PASSWORD, "Ana.Lopez");

        //Assert
        assertSame(trainers, result);
        verify(auth).authorize(USERNAME, PASSWORD);
        verify(traineeService).getAvailableTrainers("Ana.Lopez");
    }

    @Test
    void updateTrainersList_delegatesInputAndReturnsServiceList() {
        //Arrange
        List<Trainer> requested = List.of(new Trainer());
        List<Trainer> updated = List.of(new Trainer(), new Trainer());
        when(auth.authorize(USERNAME, PASSWORD)).thenReturn(true);
        when(traineeService.updateTrainersList("Ana.Lopez", requested)).thenReturn(updated);

        //Act
        List<Trainer> result = gymFacade.updateTrainersList(USERNAME, PASSWORD, "Ana.Lopez", requested);

        //Assert
        assertSame(updated, result);
        verify(auth).authorize(USERNAME, PASSWORD);
        verify(traineeService).updateTrainersList("Ana.Lopez", requested);
    }

    @Test
    void updateTrainersList_acceptsEmptyList() {
        //Arrange
        List<Trainer> requested = List.of();
        when(auth.authorize(USERNAME, PASSWORD)).thenReturn(true);
        when(traineeService.updateTrainersList("Ana.Lopez", requested)).thenReturn(requested);

        //Act
        List<Trainer> result = gymFacade.updateTrainersList(USERNAME, PASSWORD, "Ana.Lopez", requested);

        //Assert
        assertSame(requested, result);
        verify(traineeService).updateTrainersList("Ana.Lopez", requested);
    }

    @Test
    void createTraining_convertsDateAndReturnsServiceResult() {
        //Arrange
        LocalDate date = LocalDate.of(2026, 12, 2);
        Training training = new Training();
        when(auth.authorize(USERNAME, PASSWORD)).thenReturn(true);
        when(trainingService.createTraining("Ana.Lopez", "Luis.Perez", "Morning yoga", "Yoga", date, 60)).thenReturn(training);

        //Act
        Training result = gymFacade.createTraining(USERNAME, PASSWORD, "Ana.Lopez", "Luis.Perez", "Morning yoga", "Yoga", "2026-12-02", 60);

        //Assert
        assertSame(training, result);
        verify(auth).authorize(USERNAME, PASSWORD);
        verify(trainingService).createTraining("Ana.Lopez", "Luis.Perez", "Morning yoga", "Yoga", date, 60);
    }

    @Test
    void getTraining_returnsServiceResult() {
        //Arrange
        Training training = new Training();
        when(auth.authorize(USERNAME, PASSWORD)).thenReturn(true);
        when(trainingService.getTraining(3L)).thenReturn(training);

        //Act
        Training result = gymFacade.getTraining(USERNAME, PASSWORD, 3L);

        //Assert
        assertSame(training, result);
        verify(auth).authorize(USERNAME, PASSWORD);
        verify(trainingService).getTraining(3L);
    }

    @ParameterizedTest(name = "invalid credentials for protected operation {0}")
    @MethodSource("protectedOperations")
    void protectedOperations_rejectInvalidCredentials(String operation) {
        //Arrange
        when(auth.authorize(USERNAME, PASSWORD)).thenReturn(false);

        //Act
        Executable invocation = protectedCall(operation);

        //Assert
        assertThrows(AuthenticationException.class, invocation);
        verify(auth).authorize(USERNAME, PASSWORD);
        verifyNoInteractions(traineeService, trainerService, trainingService);
    }

    @Test
    void updateTrainee_rejectsInvalidCredentialsBeforeValidatingRequiredFields() {
        //Arrange
        String rejectedPassword = "wrong-pass";
        when(auth.authorize(USERNAME, rejectedPassword)).thenReturn(false);

        //Act
        Executable update = () -> gymFacade.updateTrainee(USERNAME, rejectedPassword, null, null);

        //Assert
        assertThrows(AuthenticationException.class, update);
        verify(auth).authorize(USERNAME, rejectedPassword);
        verifyNoInteractions(traineeService, trainerService, trainingService);
    }

    private static Stream<Arguments> protectedOperations() {
        return Stream.of(
                Arguments.of("updateTrainee"), Arguments.of("changePasswordOfTrainee"),
                Arguments.of("changeActiveStatusOfTrainee"), Arguments.of("deleteTrainee"),
                Arguments.of("getTrainee"), Arguments.of("getTraineesTrainingList"),
                Arguments.of("updateTrainer"), Arguments.of("changePasswordOfTrainer"),
                Arguments.of("changeActiveStatusOfTrainer"), Arguments.of("getAvailableTrainers"),
                Arguments.of("updateTrainersList"), Arguments.of("getTrainer"),
                Arguments.of("getTrainersTrainingList"), Arguments.of("createTraining"),
                Arguments.of("getTraining")
        );
    }

    private Executable protectedCall(String operation) {
        return switch (operation) {
            case "updateTrainee" -> () -> gymFacade.updateTrainee(USERNAME,PASSWORD,"target",new UpdateTraineeRequest("A",null,null,null));
            case "changePasswordOfTrainee" -> () -> gymFacade.changePasswordOfTrainee(USERNAME,PASSWORD,"target","NewPass01");
            case "changeActiveStatusOfTrainee" -> () -> gymFacade.changeActiveStatusOfTrainee(USERNAME,PASSWORD,"target");
            case "deleteTrainee" -> () -> gymFacade.deleteTrainee(USERNAME,PASSWORD,"target");
            case "getTrainee" -> () -> gymFacade.getTrainee(USERNAME,PASSWORD,"target");
            case "getTraineesTrainingList" -> () -> gymFacade.getTraineesTrainingList(USERNAME,PASSWORD,"target",null,null,null,null);
            case "updateTrainer" -> () -> gymFacade.updateTrainer(USERNAME,PASSWORD,"target",new UpdateTrainerRequest("A",null));
            case "changePasswordOfTrainer" -> () -> gymFacade.changePasswordOfTrainer(USERNAME,PASSWORD,"target","NewPass01");
            case "changeActiveStatusOfTrainer" -> () -> gymFacade.changeActiveStatusOfTrainer(USERNAME,PASSWORD,"target");
            case "getAvailableTrainers" -> () -> gymFacade.getAvailableTrainers(USERNAME,PASSWORD,"target");
            case "updateTrainersList" -> () -> gymFacade.updateTrainersList(USERNAME,PASSWORD,"target",List.of());
            case "getTrainer" -> () -> gymFacade.getTrainer(USERNAME,PASSWORD,"target");
            case "getTrainersTrainingList" -> () -> gymFacade.getTrainersTrainingList(USERNAME,PASSWORD,"target",null,null,null);
            case "createTraining" -> () -> gymFacade.createTraining(USERNAME,PASSWORD,"t","r","n","type","2026-01-01",1);
            case "getTraining" -> () -> gymFacade.getTraining(USERNAME,PASSWORD,1L);
            default -> throw new IllegalArgumentException(operation);
        };
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = " ")
    void createTrainee_rejectsMissingRequiredNames(String name) {
        //Arrange
        Executable create = () -> gymFacade.createTrainee(name, "Lopez", null, null);

        //Act / Assert
        assertThrows(IllegalArgumentException.class, create);
        verifyNoInteractions(traineeService, auth);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = " ")
    void createTrainee_rejectsMissingLastName(String lastName) {
        //Arrange
        Executable create = () -> gymFacade.createTrainee("Ana", lastName, null, null);

        //Act / Assert
        assertThrows(IllegalArgumentException.class, create);
        verifyNoInteractions(traineeService, auth);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = " ")
    void createTrainer_rejectsMissingRequiredFields(String value) {
        //Arrange
        Executable createFirst = () -> gymFacade.createTrainer(value, "Perez", "Fitness");
        Executable createLast = () -> gymFacade.createTrainer("Luis", value, "Fitness");
        Executable createSpecialization = () -> gymFacade.createTrainer("Luis", "Perez", value);

        //Act / Assert
        assertThrows(IllegalArgumentException.class, createFirst);
        assertThrows(IllegalArgumentException.class, createLast);
        assertThrows(IllegalArgumentException.class, createSpecialization);
        verifyNoInteractions(trainerService, auth);
    }

    @Test
    void createTrainee_rejectsInvalidDate() {
        //Arrange
        Executable create = () -> gymFacade.createTrainee("Ana", "Lopez", "not-a-date", null);

        //Act / Assert
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class, create);
        assertInstanceOf(java.time.format.DateTimeParseException.class, error.getCause());
        verifyNoInteractions(traineeService);
    }

    @Test
    void createTrainee_propagatesDateTimeExceptionFromService() {
        //Arrange
        java.time.DateTimeException serviceFailure = new java.time.DateTimeException("service date failure");
        when(traineeService.createTrainee("Ana", "Lopez", LocalDate.of(2000, 5, 12), "Address"))
                .thenThrow(serviceFailure);

        //Act / Assert
        java.time.DateTimeException thrown = assertThrows(java.time.DateTimeException.class,
                () -> gymFacade.createTrainee("Ana", "Lopez", "2000-05-12", "Address"));
        assertSame(serviceFailure, thrown);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = " ")
    void updateTrainee_rejectsMissingTargetUsername(String target) {
        //Arrange
        when(auth.authorize(USERNAME, PASSWORD)).thenReturn(true);
        Executable update = () -> gymFacade.updateTrainee(USERNAME, PASSWORD, target, new UpdateTraineeRequest("A",null,null,null));

        //Act / Assert
        assertThrows(IllegalArgumentException.class, update);
        verifyNoInteractions(traineeService);
    }

    @Test
    void updateTrainee_rejectsNullRequest() {
        //Arrange
        when(auth.authorize(USERNAME, PASSWORD)).thenReturn(true);

        //Act / Assert
        assertThrows(IllegalArgumentException.class, () -> gymFacade.updateTrainee(USERNAME,PASSWORD,"target",null));
        verifyNoInteractions(traineeService);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = " ")
    void updateTrainer_rejectsMissingTargetUsername(String target) {
        //Arrange
        when(auth.authorize(USERNAME, PASSWORD)).thenReturn(true);
        Executable update = () -> gymFacade.updateTrainer(USERNAME, PASSWORD, target, new UpdateTrainerRequest("A",null));

        //Act / Assert
        assertThrows(IllegalArgumentException.class, update);
        verifyNoInteractions(trainerService);
    }

    @Test
    void updateTrainer_rejectsNullRequest() {
        //Arrange
        when(auth.authorize(USERNAME, PASSWORD)).thenReturn(true);

        //Act / Assert
        assertThrows(IllegalArgumentException.class, () -> gymFacade.updateTrainer(USERNAME,PASSWORD,"target",null));
        verifyNoInteractions(trainerService);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = " ")
    void updateTrainersList_rejectsMissingTraineeUsername(String target) {
        //Arrange
        when(auth.authorize(USERNAME, PASSWORD)).thenReturn(true);

        //Act / Assert
        assertThrows(IllegalArgumentException.class,
                () -> gymFacade.updateTrainersList(USERNAME,PASSWORD,target,List.of()));
        verifyNoInteractions(traineeService);
    }

    @ParameterizedTest
    @MethodSource("trainingRequiredFields")
    void createTraining_rejectsMissingRequiredField(String field, String trainee, String trainer,
                                                    String name, String type, String date) {
        //Arrange
        when(auth.authorize(USERNAME, PASSWORD)).thenReturn(true);

        //Act / Assert
        assertThrows(IllegalArgumentException.class,
                () -> gymFacade.createTraining(USERNAME,PASSWORD,trainee,trainer,name,type,date,60));
        verifyNoInteractions(trainingService);
    }

    private static Stream<Arguments> trainingRequiredFields() {
        Stream.Builder<Arguments> values = Stream.builder();
        for (String bad : new String[]{null, "", " "}) {
            values.add(Arguments.of("trainee", bad, "trainer", "name", "type", "2026-01-01"));
            values.add(Arguments.of("trainer", "trainee", bad, "name", "type", "2026-01-01"));
            values.add(Arguments.of("name", "trainee", "trainer", bad, "type", "2026-01-01"));
            values.add(Arguments.of("type", "trainee", "trainer", "name", bad, "2026-01-01"));
            values.add(Arguments.of("date", "trainee", "trainer", "name", "type", bad));
        }
        return values.build();
    }

    @Test
    void createTraining_rejectsInvalidDate() {
        //Arrange
        when(auth.authorize(USERNAME, PASSWORD)).thenReturn(true);

        //Act / Assert
        assertThrows(IllegalArgumentException.class,
                () -> gymFacade.createTraining(USERNAME,PASSWORD,"t","r","n","type","bad-date",60));
        verifyNoInteractions(trainingService);
    }

    @ParameterizedTest
    @MethodSource("dateFilters")
    void getTraineesTrainingList_convertsOptionalDates(String from, String to, LocalDate expectedFrom, LocalDate expectedTo) {
        //Arrange
        List<Training> expected = List.of(new Training());
        when(auth.authorize(USERNAME, PASSWORD)).thenReturn(true);
        when(trainingService.getTraineesTrainingList("trainee", expectedFrom, expectedTo, "Jorge", "yoga")).thenReturn(expected);

        //Act
        List<Training> result = gymFacade.getTraineesTrainingList(USERNAME,PASSWORD,"trainee",from,to,"Jorge","yoga");

        //Assert
        assertSame(expected, result);
        verify(trainingService).getTraineesTrainingList("trainee", expectedFrom, expectedTo, "Jorge", "yoga");
    }

    @ParameterizedTest
    @MethodSource("dateFilters")
    void getTrainersTrainingList_convertsOptionalDates(String from, String to, LocalDate expectedFrom, LocalDate expectedTo) {
        //Arrange
        List<Training> expected = List.of(new Training());
        when(auth.authorize(USERNAME, PASSWORD)).thenReturn(true);
        when(trainingService.getTrainersTrainingList("trainer", expectedFrom, expectedTo, "Ana")).thenReturn(expected);

        //Act
        List<Training> result = gymFacade.getTrainersTrainingList(USERNAME,PASSWORD,"trainer",from,to,"Ana");

        //Assert
        assertSame(expected, result);
        verify(trainingService).getTrainersTrainingList("trainer", expectedFrom, expectedTo, "Ana");
    }

    private static Stream<Arguments> dateFilters() {
        return Stream.of(
                Arguments.of("2026-01-01", "2026-01-31", LocalDate.of(2026,1,1), LocalDate.of(2026,1,31)),
                Arguments.of("2026-01-01", null, LocalDate.of(2026,1,1), null),
                Arguments.of(null, "2026-01-31", null, LocalDate.of(2026,1,31)),
                Arguments.of(null, null, null, null));
    }

    @ParameterizedTest
    @MethodSource("invalidDateFilter")
    void trainingListSearch_rejectsInvalidDates(boolean traineeSearch, boolean invalidFrom) {
        //Arrange
        when(auth.authorize(USERNAME, PASSWORD)).thenReturn(true);
        String from = invalidFrom ? "bad" : null;
        String to = invalidFrom ? null : "bad";

        //Act / Assert
        assertThrows(IllegalArgumentException.class, () -> {
            if (traineeSearch) gymFacade.getTraineesTrainingList(USERNAME,PASSWORD,"trainee",from,to,null,null);
            else gymFacade.getTrainersTrainingList(USERNAME,PASSWORD,"trainer",from,to,null);
        });
        verifyNoInteractions(trainingService);
    }

    private static Stream<Arguments> invalidDateFilter() {
        return Stream.of(Arguments.of(true,true), Arguments.of(true,false),
                Arguments.of(false,true), Arguments.of(false,false));
    }

    @Test
    void getTraineesTrainingList_rejectsNullUsername() {
        //Arrange
        when(auth.authorize(USERNAME, PASSWORD)).thenReturn(true);

        //Act / Assert
        assertThrows(IllegalArgumentException.class,
                () -> gymFacade.getTraineesTrainingList(USERNAME,PASSWORD,null,null,null,null,null));
        verifyNoInteractions(trainingService);
    }

    @Test
    void getTrainersTrainingList_rejectsNullUsername() {
        //Arrange
        when(auth.authorize(USERNAME, PASSWORD)).thenReturn(true);

        //Act / Assert
        assertThrows(IllegalArgumentException.class,
                () -> gymFacade.getTrainersTrainingList(USERNAME,PASSWORD,null,null,null,null));
        verifyNoInteractions(trainingService);
    }
}
