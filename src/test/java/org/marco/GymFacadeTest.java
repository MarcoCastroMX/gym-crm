package org.marco;

import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.function.Executable;
import org.marco.auth.AuthenticationService;
import org.marco.monitoring.metrics.TrainingMetrics;
import org.marco.user.service.UserService;
import org.marco.training.dto.RegisterTrainingRequest;
import org.marco.trainee2trainer.model.Trainee2Trainer;
import org.marco.trainer.dto.TrainerAndRelationsDTO;
import org.marco.trainee.dto.TraineeAndRelationsDTO;
import org.marco.trainee.dto.UpdateTraineeRequest;
import org.marco.trainee.model.Trainee;
import org.marco.trainer.dto.UpdateTrainerRequest;
import org.marco.exception.AuthenticationException;
import org.marco.trainee.service.TraineeService;
import org.marco.trainer.model.Trainer;
import org.marco.trainer.service.TrainerService;
import org.marco.training.model.Training;
import org.marco.training.service.TrainingService;
import org.marco.trainingType.model.TrainingType;
import org.marco.trainingType.service.TrainingTypeService;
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
    @Mock private TrainingTypeService trainingTypeService;
    @Mock private UserService userService;

    private SimpleMeterRegistry meterRegistry;
    private GymFacade gymFacade;

    @BeforeEach
    void setUp() {
        meterRegistry = new SimpleMeterRegistry();
        gymFacade = new GymFacade(traineeService, trainerService, trainingService,
                trainingTypeService, userService, auth, new TrainingMetrics(meterRegistry));
    }

    @AfterEach
    void closeMeterRegistry() {
        meterRegistry.close();
    }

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
    void updateTraineeProfile_returnsProfileAndRelations() {
        //Arrange
        UpdateTraineeRequest request = new UpdateTraineeRequest("Anabel", "Lopez", null, null, true);
        Trainee trainee = new Trainee();
        when(auth.authorize(USERNAME, PASSWORD)).thenReturn(true);
        when(traineeService.updateTrainee("Ana.Lopez", request)).thenReturn(trainee);

        List<Trainee2Trainer> relations = List.of(new Trainee2Trainer(trainee, new Trainer()));
        when(traineeService.getAllTrainersFromTrainee(trainee)).thenReturn(relations);

        //Act
        TraineeAndRelationsDTO result = gymFacade.updateTraineeProfile(USERNAME, PASSWORD, "Ana.Lopez", request);

        //Assert
        assertSame(trainee, result.trainee());
        assertEquals(relations, result.relations());
        verify(auth).authorize(USERNAME, PASSWORD);
        verify(traineeService).updateTrainee("Ana.Lopez", request);
        verify(traineeService).getAllTrainersFromTrainee(trainee);
    }

    @Test
    void changeUserPassword_authorizesAndDelegatesForAuthenticatedUser() {
        when(auth.authorize(USERNAME, PASSWORD)).thenReturn(true);

        gymFacade.changeUserPassword(USERNAME, PASSWORD, "NewPass01");

        var calls = inOrder(auth, userService);
        calls.verify(auth).authorize(USERNAME, PASSWORD);
        calls.verify(userService).changeUserPassword(USERNAME, "NewPass01");
    }

    @Test
    void changeActiveStatusOfTrainee_authorizesAndDelegates() {
        //Arrange
        Trainee trainee = new Trainee();
        when(auth.authorize(USERNAME, PASSWORD)).thenReturn(true);
        when(traineeService.changeActiveStatus("Ana.Lopez", false)).thenReturn(trainee);

        //Act
        Trainee result = gymFacade.changeActiveStatusOfTrainee(USERNAME, PASSWORD, "Ana.Lopez", false);

        //Assert
        assertSame(trainee, result);
        verify(auth).authorize(USERNAME, PASSWORD);
        verify(traineeService).changeActiveStatus("Ana.Lopez", false);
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
    void getTraineeProfile_returnsProfileAndRelations() {
        //Arrange
        Trainee trainee = new Trainee();
        when(auth.authorize(USERNAME, PASSWORD)).thenReturn(true);
        when(traineeService.getTrainee("Ana.Lopez")).thenReturn(trainee);

        List<Trainee2Trainer> relations = List.of(new Trainee2Trainer(trainee, new Trainer()));
        when(traineeService.getAllTrainersFromTrainee(trainee)).thenReturn(relations);

        //Act
        TraineeAndRelationsDTO result = gymFacade.getTraineeProfile(USERNAME, PASSWORD, "Ana.Lopez");

        //Assert
        assertSame(trainee, result.trainee());
        assertEquals(relations, result.relations());
        verify(auth).authorize(USERNAME, PASSWORD);
        verify(traineeService).getTrainee("Ana.Lopez");
        verify(traineeService).getAllTrainersFromTrainee(trainee);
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
    void updateTrainerProfile_returnsProfileAndRelations() {
        //Arrange
        UpdateTrainerRequest request = new UpdateTrainerRequest("Luis", "Perez", null, true);
        Trainer trainer = new Trainer();
        when(auth.authorize(USERNAME, PASSWORD)).thenReturn(true);
        when(trainerService.updateTrainer("Luis.Perez", request)).thenReturn(trainer);

        List<Trainee2Trainer> relations = List.of(new Trainee2Trainer(new Trainee(), trainer));
        when(trainerService.getAllTraineesFromTrainer(trainer)).thenReturn(relations);

        //Act
        TrainerAndRelationsDTO result = gymFacade.updateTrainerProfile(USERNAME, PASSWORD, "Luis.Perez", request);

        //Assert
        assertSame(trainer, result.trainer());
        assertEquals(relations, result.relations());
        verify(auth).authorize(USERNAME, PASSWORD);
        verify(trainerService).updateTrainer("Luis.Perez", request);
        verify(trainerService).getAllTraineesFromTrainer(trainer);
    }

    @Test
    void changeActiveStatusOfTrainer_authorizesAndDelegates() {
        //Arrange
        Trainer trainer = new Trainer();
        when(auth.authorize(USERNAME, PASSWORD)).thenReturn(true);
        when(trainerService.changeActiveStatus("Luis.Perez", false)).thenReturn(trainer);

        //Act
        Trainer result = gymFacade.changeActiveStatusOfTrainer(USERNAME, PASSWORD, "Luis.Perez", false);

        //Assert
        assertSame(trainer, result);
        verify(auth).authorize(USERNAME, PASSWORD);
        verify(trainerService).changeActiveStatus("Luis.Perez", false);
    }

    @Test
    void getTrainerProfile_returnsProfileAndRelations() {
        //Arrange
        Trainer trainer = new Trainer();
        when(auth.authorize(USERNAME, PASSWORD)).thenReturn(true);
        when(trainerService.getTrainer("Luis.Perez")).thenReturn(trainer);

        List<Trainee2Trainer> relations = List.of(new Trainee2Trainer(new Trainee(), trainer));
        when(trainerService.getAllTraineesFromTrainer(trainer)).thenReturn(relations);

        //Act
        TrainerAndRelationsDTO result = gymFacade.getTrainerProfile(USERNAME, PASSWORD, "Luis.Perez");

        //Assert
        assertSame(trainer, result.trainer());
        assertEquals(relations, result.relations());
        verify(auth).authorize(USERNAME, PASSWORD);
        verify(trainerService).getTrainer("Luis.Perez");
        verify(trainerService).getAllTraineesFromTrainer(trainer);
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
        List<String> requested = List.of("Luis.Perez", "Ana.Ruiz");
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
        List<String> requested = List.of();
        List<Trainer> updated = List.of();
        when(auth.authorize(USERNAME, PASSWORD)).thenReturn(true);
        when(traineeService.updateTrainersList("Ana.Lopez", requested)).thenReturn(updated);

        //Act
        List<Trainer> result = gymFacade.updateTrainersList(USERNAME, PASSWORD, "Ana.Lopez", requested);

        //Assert
        assertSame(updated, result);
        verify(traineeService).updateTrainersList("Ana.Lopez", requested);
    }

    @Test
    void createTraining_delegatesRequestFieldsAndReturnsServiceResult() {
        //Arrange
        LocalDate date = LocalDate.of(2026, 12, 2);
        Training training = new Training();
        when(auth.authorize(USERNAME, PASSWORD)).thenReturn(true);
        when(trainingService.createTraining("Ana.Lopez", "Luis.Perez", "Morning yoga", "Yoga", date, 60)).thenReturn(training);

        //Act
        Training result = gymFacade.createTraining(USERNAME, PASSWORD,
                new RegisterTrainingRequest("Ana.Lopez", "Luis.Perez", "Morning yoga", "Yoga", date, 60));

        //Assert
        assertSame(training, result);
        verify(auth).authorize(USERNAME, PASSWORD);
        verify(trainingService).createTraining("Ana.Lopez", "Luis.Perez", "Morning yoga", "Yoga", date, 60);
        assertEquals(1.0, meterRegistry.get("gym.trainings.created").counter().count());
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

    @Test
    void getAllTrainingTypes_authorizesAndReturnsCatalog() {
        //Arrange
        List<TrainingType> catalog = List.of(new TrainingType("Yoga"), new TrainingType("Boxing"));
        when(auth.authorize(USERNAME, PASSWORD)).thenReturn(true);
        when(trainingTypeService.getAllTrainingTypes()).thenReturn(catalog);

        //Act
        List<TrainingType> result = gymFacade.getAllTrainingTypes(USERNAME, PASSWORD);

        //Assert
        assertSame(catalog, result);
        var calls = inOrder(auth, trainingTypeService);
        calls.verify(auth).authorize(USERNAME, PASSWORD);
        calls.verify(trainingTypeService).getAllTrainingTypes();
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
        verifyNoInteractions(traineeService, trainerService, trainingService, userService, trainingTypeService);
    }

    @Test
    void updateTraineeProfile_rejectsInvalidCredentialsBeforeValidatingRequiredFields() {
        //Arrange
        String rejectedPassword = "wrong-pass";
        when(auth.authorize(USERNAME, rejectedPassword)).thenReturn(false);

        //Act
        Executable update = () -> gymFacade.updateTraineeProfile(USERNAME, rejectedPassword, null, null);

        //Assert
        assertThrows(AuthenticationException.class, update);
        verify(auth).authorize(USERNAME, rejectedPassword);
        verifyNoInteractions(traineeService, trainerService, trainingService);
    }

    private static Stream<Arguments> protectedOperations() {
        return Stream.of(
                Arguments.of("updateTraineeProfile"), Arguments.of("changeUserPassword"),
                Arguments.of("changeActiveStatusOfTrainee"), Arguments.of("deleteTrainee"),
                Arguments.of("getTraineeProfile"), Arguments.of("getTraineesTrainingList"),
                Arguments.of("updateTrainerProfile"),
                Arguments.of("changeActiveStatusOfTrainer"), Arguments.of("getAvailableTrainers"),
                Arguments.of("updateTrainersList"), Arguments.of("getTrainerProfile"),
                Arguments.of("getTrainersTrainingList"), Arguments.of("createTraining"),
                Arguments.of("getTraining"), Arguments.of("getAllTrainingTypes")
        );
    }

    private Executable protectedCall(String operation) {
        return switch (operation) {
            case "updateTraineeProfile" -> () -> gymFacade.updateTraineeProfile(USERNAME,PASSWORD,"target",new UpdateTraineeRequest("Ana", "Lopez", null, null, true));
            case "changeUserPassword" -> () -> gymFacade.changeUserPassword(USERNAME, PASSWORD, "NewPass01");
            case "changeActiveStatusOfTrainee" -> () -> gymFacade.changeActiveStatusOfTrainee(USERNAME,PASSWORD,"target",false);
            case "deleteTrainee" -> () -> gymFacade.deleteTrainee(USERNAME,PASSWORD,"target");
            case "getTraineeProfile" -> () -> gymFacade.getTraineeProfile(USERNAME,PASSWORD,"target");
            case "getTraineesTrainingList" -> () -> gymFacade.getTraineesTrainingList(USERNAME,PASSWORD,"target",null,null,null,null);
            case "updateTrainerProfile" -> () -> gymFacade.updateTrainerProfile(USERNAME,PASSWORD,"target",new UpdateTrainerRequest("Luis", "Perez", null, true));
            case "changeActiveStatusOfTrainer" -> () -> gymFacade.changeActiveStatusOfTrainer(USERNAME,PASSWORD,"target",false);
            case "getAvailableTrainers" -> () -> gymFacade.getAvailableTrainers(USERNAME,PASSWORD,"target");
            case "updateTrainersList" -> () -> gymFacade.updateTrainersList(USERNAME,PASSWORD,"target",List.of());
            case "getTrainerProfile" -> () -> gymFacade.getTrainerProfile(USERNAME,PASSWORD,"target");
            case "getTrainersTrainingList" -> () -> gymFacade.getTrainersTrainingList(USERNAME,PASSWORD,"target",null,null,null);
            case "createTraining" -> () -> gymFacade.createTraining(USERNAME, PASSWORD,
                    new RegisterTrainingRequest("Trainee.A", "Trainer.B", "Morning yoga", "Yoga", LocalDate.of(2026, 1, 1), 60));
            case "getTraining" -> () -> gymFacade.getTraining(USERNAME,PASSWORD,1L);
            case "getAllTrainingTypes" -> () -> gymFacade.getAllTrainingTypes(USERNAME, PASSWORD);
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
        Executable update = () -> gymFacade.updateTraineeProfile(USERNAME, PASSWORD, target, new UpdateTraineeRequest("Ana", "Lopez", null, null, true));

        //Act / Assert
        assertThrows(IllegalArgumentException.class, update);
        verifyNoInteractions(traineeService);
    }

    @Test
    void updateTraineeProfile_rejectsNullRequest() {
        //Arrange
        when(auth.authorize(USERNAME, PASSWORD)).thenReturn(true);

        //Act / Assert
        assertThrows(IllegalArgumentException.class, () -> gymFacade.updateTraineeProfile(USERNAME,PASSWORD,"target",null));
        verifyNoInteractions(traineeService);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = " ")
    void updateTrainer_rejectsMissingTargetUsername(String target) {
        //Arrange
        when(auth.authorize(USERNAME, PASSWORD)).thenReturn(true);
        Executable update = () -> gymFacade.updateTrainerProfile(USERNAME, PASSWORD, target, new UpdateTrainerRequest("Luis", "Perez", null, true));

        //Act / Assert
        assertThrows(IllegalArgumentException.class, update);
        verifyNoInteractions(trainerService);
    }

    @Test
    void updateTrainerProfile_rejectsNullRequest() {
        //Arrange
        when(auth.authorize(USERNAME, PASSWORD)).thenReturn(true);

        //Act / Assert
        assertThrows(IllegalArgumentException.class, () -> gymFacade.updateTrainerProfile(USERNAME,PASSWORD,"target",null));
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

    @Test
    void createTraining_rejectsNullRequest() {
        when(auth.authorize(USERNAME, PASSWORD)).thenReturn(true);

        assertThrows(IllegalArgumentException.class, () -> gymFacade.createTraining(USERNAME, PASSWORD, null));

        verifyNoInteractions(trainingService);
        assertEquals(0.0, meterRegistry.get("gym.trainings.created").counter().count());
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
        assertEquals(1L, meterRegistry.get("gym.trainee.training.history.duration").timer().count());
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
