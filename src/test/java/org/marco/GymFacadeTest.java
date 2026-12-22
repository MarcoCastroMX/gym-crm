package org.marco;

import org.marco.user.model.User;
import org.junit.jupiter.params.provider.ValueSource;

import org.marco.auth.JwtTestSupport;
import org.marco.exception.AuthorizationException;
import org.marco.revokedToken.service.RevokedTokenService;
import org.marco.user.dto.CreatedUser;
import org.springframework.security.oauth2.jwt.Jwt;
import java.util.Date;

import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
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
    private static final Jwt TRAINEE_JWT = JwtTestSupport.jwt("Ana.Lopez");
    private static final String TRAINER_USERNAME = "Luis.Perez";
    private static final Jwt TRAINER_JWT = JwtTestSupport.jwt(TRAINER_USERNAME);
    private static final String PASSWORD = "test-pass1";

    @Mock private AuthenticationService auth;
    @Mock private TraineeService traineeService;
    @Mock private TrainerService trainerService;
    @Mock private TrainingService trainingService;
    @Mock private RevokedTokenService revokedTokenService;
    @Mock private UserService userService;

    private SimpleMeterRegistry meterRegistry;
    private GymFacade gymFacade;

    @BeforeEach
    void setUp() {
        meterRegistry = new SimpleMeterRegistry();
        gymFacade = new GymFacade(traineeService, trainerService, trainingService,
                userService, auth, new TrainingMetrics(meterRegistry), revokedTokenService);
    }

    @AfterEach
    void closeMeterRegistry() {
        meterRegistry.close();
    }

    @Test
    void createTrainee_convertsDateAndReturnsServiceResult() {
        //Arrange
        CreatedUser created = new CreatedUser(new User(), "GeneratedPass01");
        LocalDate date = LocalDate.of(2000, 5, 12);
        when(traineeService.createTrainee("Ana", "Lopez", date, "Mexico City")).thenReturn(created);

        //Act
        CreatedUser result = gymFacade.createTrainee("Ana", "Lopez", "2000-05-12", "Mexico City");

        //Assert
        assertSame(created, result);
        verify(traineeService).createTrainee("Ana", "Lopez", date, "Mexico City");
        verifyNoInteractions(auth);
    }

    @Test
    void createTrainee_allowsMissingOptionalDateAndAddress() {
        //Arrange
        CreatedUser created = new CreatedUser(new User(), "GeneratedPass01");
        when(traineeService.createTrainee("Ana", "Lopez", null, null)).thenReturn(created);

        //Act
        CreatedUser result = gymFacade.createTrainee("Ana", "Lopez", null, null);

        //Assert
        assertSame(created, result);
        verify(traineeService).createTrainee("Ana", "Lopez", null, null);
        verifyNoInteractions(auth);
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void updateTraineeProfile_returnsProfileAndRelations(boolean active) {
        //Arrange
        UpdateTraineeRequest request = new UpdateTraineeRequest("Anabel", "Lopez", null, null, active);
        Trainee trainee = new Trainee(new User("Ana", "Lopez", "Ana.Lopez", "stored-hash"), null, null);
        trainee.getUser().setActive(active);
        when(traineeService.updateTrainee("Ana.Lopez", request)).thenReturn(trainee);

        List<Trainee2Trainer> relations = List.of(new Trainee2Trainer(trainee, new Trainer()));
        when(traineeService.getAllTrainersFromTrainee(trainee)).thenReturn(relations);

        //Act
        TraineeAndRelationsDTO result = gymFacade.updateTraineeProfile(TRAINEE_JWT, "Ana.Lopez", request);

        //Assert
        assertSame(trainee, result.trainee());
        assertEquals(relations, result.relations());
        verify(traineeService).updateTrainee("Ana.Lopez", request);
        verify(traineeService).getAllTrainersFromTrainee(trainee);
        verify(revokedTokenService, times(active ? 0 : 1))
                .revokedToken(JwtTestSupport.TOKEN_ID, Date.from(JwtTestSupport.EXPIRES_AT));
    }

    @Test
    void changeUserPassword_delegatesForAuthenticatedUser() {
        gymFacade.changeUserPassword(USERNAME, "NewPass01");

        verify(userService).changeUserPassword(USERNAME, "NewPass01");
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void changeActiveStatusOfTrainee_authorizesAndDelegates(boolean active) {
        //Arrange
        Trainee trainee = new Trainee(new User("Ana", "Lopez", "Ana.Lopez", "stored-hash"), null, null);
        trainee.getUser().setActive(active);
        when(traineeService.changeActiveStatus("Ana.Lopez", active)).thenReturn(trainee);

        //Act
        Trainee result = gymFacade.changeActiveStatusOfTrainee(TRAINEE_JWT, "Ana.Lopez", active);

        //Assert
        assertSame(trainee, result);
        verify(revokedTokenService, times(active ? 0 : 1)).revokedToken(JwtTestSupport.TOKEN_ID, Date.from(JwtTestSupport.EXPIRES_AT));
        verify(traineeService).changeActiveStatus("Ana.Lopez", active);
    }

    @Test
    void deleteTrainee_delegatesToService() {
        gymFacade.deleteTrainee("Ana.Lopez", "Ana.Lopez");

        //Assert
        verify(traineeService).deleteTrainee("Ana.Lopez");
    }

    @Test
    void getTraineeProfile_returnsProfileAndRelations() {
        //Arrange
        Trainee trainee = new Trainee();
        when(traineeService.getTrainee("Ana.Lopez")).thenReturn(trainee);

        List<Trainee2Trainer> relations = List.of(new Trainee2Trainer(trainee, new Trainer()));
        when(traineeService.getAllTrainersFromTrainee(trainee)).thenReturn(relations);

        //Act
        TraineeAndRelationsDTO result = gymFacade.getTraineeProfile("Ana.Lopez", "Ana.Lopez");

        //Assert
        assertSame(trainee, result.trainee());
        assertEquals(relations, result.relations());
        verify(traineeService).getTrainee("Ana.Lopez");
        verify(traineeService).getAllTrainersFromTrainee(trainee);
    }

    @Test
    void createTrainer_delegatesSpecializationAndReturnsServiceResult() {
        //Arrange
        CreatedUser created = new CreatedUser(new User(), "GeneratedPass01");
        when(trainerService.createTrainer("Luis", "Perez", "Fitness")).thenReturn(created);

        //Act
        CreatedUser result = gymFacade.createTrainer("Luis", "Perez", "Fitness");

        //Assert
        assertSame(created, result);
        verify(trainerService).createTrainer("Luis", "Perez", "Fitness");
        verifyNoInteractions(auth);
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void updateTrainerProfile_returnsProfileAndRelations(boolean active) {
        //Arrange
        UpdateTrainerRequest request = new UpdateTrainerRequest("Luis", "Perez", null, active);
        User user = new User("Luis", "Perez", TRAINER_USERNAME, "stored-hash");
        user.setActive(active);
        Trainer trainer = new Trainer(user, new TrainingType("Yoga"));
        when(trainerService.updateTrainer("Luis.Perez", request)).thenReturn(trainer);

        List<Trainee2Trainer> relations = List.of(new Trainee2Trainer(new Trainee(), trainer));
        when(trainerService.getAllTraineesFromTrainer(trainer)).thenReturn(relations);

        //Act
        TrainerAndRelationsDTO result = gymFacade.updateTrainerProfile(TRAINER_JWT, "Luis.Perez", request);

        //Assert
        assertSame(trainer, result.trainer());
        assertEquals(relations, result.relations());
        verify(trainerService).updateTrainer("Luis.Perez", request);
        verify(trainerService).getAllTraineesFromTrainer(trainer);
        verify(revokedTokenService, times(active ? 0 : 1))
                .revokedToken(JwtTestSupport.TOKEN_ID, Date.from(JwtTestSupport.EXPIRES_AT));
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void changeActiveStatusOfTrainer_authorizesAndDelegates(boolean active) {
        //Arrange
        User user = new User("Luis", "Perez", TRAINER_USERNAME, "stored-hash");
        user.setActive(active);
        Trainer trainer = new Trainer(user, new TrainingType("Yoga"));
        when(trainerService.changeActiveStatus(TRAINER_USERNAME, active)).thenReturn(trainer);

        //Act
        Trainer result = gymFacade.changeActiveStatusOfTrainer(TRAINER_JWT, TRAINER_USERNAME, active);

        //Assert
        assertSame(trainer, result);
        verify(trainerService).changeActiveStatus(TRAINER_USERNAME, active);
        verify(revokedTokenService, times(active ? 0 : 1))
                .revokedToken(JwtTestSupport.TOKEN_ID, Date.from(JwtTestSupport.EXPIRES_AT));
    }

    @Test
    void getTrainerProfile_returnsProfileAndRelations() {
        //Arrange
        Trainer trainer = new Trainer();
        when(trainerService.getTrainer("Luis.Perez")).thenReturn(trainer);

        List<Trainee2Trainer> relations = List.of(new Trainee2Trainer(new Trainee(), trainer));
        when(trainerService.getAllTraineesFromTrainer(trainer)).thenReturn(relations);

        //Act
        TrainerAndRelationsDTO result = gymFacade.getTrainerProfile(TRAINER_USERNAME, TRAINER_USERNAME);

        //Assert
        assertSame(trainer, result.trainer());
        assertEquals(relations, result.relations());
        verify(trainerService).getTrainer("Luis.Perez");
        verify(trainerService).getAllTraineesFromTrainer(trainer);
    }

    @Test
    void getAvailableTrainers_delegatesAndReturnsList() {
        //Arrange
        List<Trainer> trainers = List.of(new Trainer());
        when(traineeService.getAvailableTrainers("Ana.Lopez")).thenReturn(trainers);

        //Act
        List<Trainer> result = gymFacade.getAvailableTrainers("Ana.Lopez", "Ana.Lopez");

        //Assert
        assertSame(trainers, result);
        verify(traineeService).getAvailableTrainers("Ana.Lopez");
    }

    @Test
    void updateTrainersList_delegatesInputAndReturnsServiceList() {
        //Arrange
        List<String> requested = List.of("Luis.Perez", "Ana.Ruiz");
        List<Trainer> updated = List.of(new Trainer(), new Trainer());
        when(traineeService.updateTrainersList("Ana.Lopez", requested)).thenReturn(updated);

        //Act
        List<Trainer> result = gymFacade.updateTrainersList("Ana.Lopez", "Ana.Lopez", requested);

        //Assert
        assertSame(updated, result);
        verify(traineeService).updateTrainersList("Ana.Lopez", requested);
    }

    @Test
    void updateTrainersList_acceptsEmptyList() {
        //Arrange
        List<String> requested = List.of();
        List<Trainer> updated = List.of();
        when(traineeService.updateTrainersList("Ana.Lopez", requested)).thenReturn(updated);

        //Act
        List<Trainer> result = gymFacade.updateTrainersList("Ana.Lopez", "Ana.Lopez", requested);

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
        verifyNoInteractions(traineeService, trainerService, trainingService, userService);
    }

    private static Stream<Arguments> protectedOperations() {
        return Stream.of(Arguments.of("createTraining"), Arguments.of("getTraining"));
    }

    private Executable protectedCall(String operation) {
        return switch (operation) {
            case "createTraining" -> () -> gymFacade.createTraining(USERNAME, PASSWORD, null);
            case "getTraining" -> () -> gymFacade.getTraining(USERNAME, PASSWORD, 1L);
            default -> throw new IllegalArgumentException(operation);
        };
    }

    @ParameterizedTest
    @ValueSource(strings = {"profile", "update", "history", "status"})
    void trainerOperations_rejectAnotherAccount(String operation) {
        String target = "Other.Trainer";
        Executable invocation = switch (operation) {
            case "profile" -> () -> gymFacade.getTrainerProfile(TRAINER_USERNAME, target);
            case "update" -> () -> gymFacade.updateTrainerProfile(TRAINER_JWT, target, null);
            case "history" -> () -> gymFacade.getTrainersTrainingList(TRAINER_USERNAME, target, null, null, null);
            case "status" -> () -> gymFacade.changeActiveStatusOfTrainer(TRAINER_JWT, target, false);
            default -> throw new IllegalArgumentException(operation);
        };

        assertThrows(AuthorizationException.class, invocation);
        verifyNoInteractions(trainerService, trainingService, revokedTokenService);
    }

    @ParameterizedTest
    @ValueSource(strings = {"profile", "update", "delete", "available", "assignments", "history", "status"})
    void traineeOperations_rejectAnotherAccount(String operation) {
        String target = "Other.Trainee";
        String subject = TRAINEE_JWT.getSubject();
        Executable invocation = switch (operation) {
            case "profile" -> () -> gymFacade.getTraineeProfile(subject, target);
            case "update" -> () -> gymFacade.updateTraineeProfile(TRAINEE_JWT, target, null);
            case "delete" -> () -> gymFacade.deleteTrainee(subject, target);
            case "available" -> () -> gymFacade.getAvailableTrainers(subject, target);
            case "assignments" -> () -> gymFacade.updateTrainersList(subject, target, List.of());
            case "history" -> () -> gymFacade.getTraineesTrainingList(subject, target, null, null, null, null);
            case "status" -> () -> gymFacade.changeActiveStatusOfTrainee(TRAINEE_JWT, target, false);
            default -> throw new IllegalArgumentException(operation);
        };
        assertThrows(AuthorizationException.class, invocation);
        verifyNoInteractions(traineeService, trainingService, revokedTokenService);
        assertEquals(0L, meterRegistry.get("gym.trainee.training.history.duration").timer().count());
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
        Executable update = () -> gymFacade.updateTraineeProfile(TRAINEE_JWT, target, new UpdateTraineeRequest("Ana", "Lopez", null, null, true));

        //Act / Assert
        assertThrows(IllegalArgumentException.class, update);
        verifyNoInteractions(traineeService);
    }

    @Test
    void updateTraineeProfile_rejectsNullRequest() {
        //Arrange

        //Act / Assert
        assertThrows(IllegalArgumentException.class, () -> gymFacade.updateTraineeProfile(TRAINEE_JWT, "Ana.Lopez", null));
        verifyNoInteractions(traineeService);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = " ")
    void updateTrainer_rejectsMissingTargetUsername(String target) {
        //Arrange
        Executable update = () -> gymFacade.updateTrainerProfile(TRAINER_JWT, target, new UpdateTrainerRequest("Luis", "Perez", null, true));

        //Act / Assert
        assertThrows(IllegalArgumentException.class, update);
        verifyNoInteractions(trainerService);
    }

    @Test
    void updateTrainerProfile_rejectsNullRequest() {
        //Arrange

        //Act / Assert
        assertThrows(IllegalArgumentException.class, () -> gymFacade.updateTrainerProfile(TRAINER_JWT, TRAINER_USERNAME, null));
        verifyNoInteractions(trainerService);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = " ")
    void updateTrainersList_rejectsMissingTraineeUsername(String target) {
        //Arrange

        //Act / Assert
        assertThrows(IllegalArgumentException.class,
                () -> gymFacade.updateTrainersList(target, target,List.of()));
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
        when(trainingService.getTraineesTrainingList("trainee", expectedFrom, expectedTo, "Jorge", "yoga")).thenReturn(expected);

        //Act
        List<Training> result = gymFacade.getTraineesTrainingList("trainee", "trainee",from,to,"Jorge","yoga");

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
        when(trainingService.getTrainersTrainingList("trainer", expectedFrom, expectedTo, "Ana")).thenReturn(expected);

        //Act
        List<Training> result = gymFacade.getTrainersTrainingList("trainer", "trainer", from, to, "Ana");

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
        String from = invalidFrom ? "bad" : null;
        String to = invalidFrom ? null : "bad";

        //Act / Assert
        assertThrows(IllegalArgumentException.class, () -> {
            if (traineeSearch) gymFacade.getTraineesTrainingList("trainee", "trainee", from, to, null, null);
            else gymFacade.getTrainersTrainingList("trainer", "trainer", from, to, null);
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

        //Act / Assert
        assertThrows(IllegalArgumentException.class,
                () -> gymFacade.getTraineesTrainingList(null, null,null,null,null,null));
        verifyNoInteractions(trainingService);
    }

    @Test
    void getTrainersTrainingList_rejectsNullUsername() {
        //Arrange

        //Act / Assert
        assertThrows(IllegalArgumentException.class,
                () -> gymFacade.getTrainersTrainingList(TRAINER_USERNAME, null, null, null, null));
        verifyNoInteractions(trainingService);
    }
}
