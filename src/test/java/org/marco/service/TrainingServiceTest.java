package org.marco.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.marco.exception.EntityNotFoundException;
import org.marco.trainee.model.Trainee;
import org.marco.trainee.service.TraineeService;
import org.marco.trainer.model.Trainer;
import org.marco.trainer.service.TrainerService;
import org.marco.training.model.Training;
import org.marco.trainingType.model.TrainingType;
import org.marco.trainee2trainer.model.Trainee2Trainer;
import org.marco.trainee2trainer.repository.Trainee2TrainerDao;
import org.marco.training.repository.TrainingDao;
import org.marco.trainingType.repository.TrainingTypeDao;
import org.marco.training.service.TrainingService;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TrainingServiceTest {

    private static final String TRAINEE_USERNAME = "Ana.Lopez";
    private static final String TRAINER_USERNAME = "Luis.Perez";
    private static final String TRAINING_NAME = "Morning yoga";
    private static final String TYPE_NAME = "yoga";
    private static final String UNKNOWN_TYPE = "unknown";
    private static final int DURATION = 60;
    private static final LocalDate TRAINING_DATE = LocalDate.of(2026, 12, 2);
    private static final LocalDate FROM = LocalDate.of(2026, 12, 1);
    private static final LocalDate TO = LocalDate.of(2026, 12, 31);

    @Mock
    private TraineeService traineeService;
    @Mock
    private TrainerService trainerService;
    @Mock
    private TrainingDao trainingDao;
    @Mock
    private TrainingTypeDao trainingTypeDao;
    @Mock
    private Trainee2TrainerDao trainee2TrainerDao;
    @InjectMocks
    private TrainingService trainingService;

    @Test
    void createTraining_createsAndReturnsTraining() {
        //Arrange
        Trainee trainee = new Trainee();
        Trainer trainer = new Trainer();
        TrainingType type = new TrainingType(TYPE_NAME);
        Training saved = new Training(trainee, trainer, TRAINING_NAME, type, TRAINING_DATE, DURATION);
        when(traineeService.getTrainee(TRAINEE_USERNAME)).thenReturn(trainee);
        when(trainerService.getTrainer(TRAINER_USERNAME)).thenReturn(trainer);
        when(trainingTypeDao.findTrainingTypeByName(TYPE_NAME)).thenReturn(Optional.of(type));
        when(trainee2TrainerDao.existsByTraineeAndTrainer(trainee, trainer)).thenReturn(false);
        when(trainingDao.createTraining(any(Training.class))).thenReturn(saved);

        //Act
        Training result = trainingService.createTraining(
                TRAINEE_USERNAME, TRAINER_USERNAME, TRAINING_NAME, TYPE_NAME, TRAINING_DATE, DURATION);

        //Assert
        ArgumentCaptor<Training> captor = ArgumentCaptor.forClass(Training.class);
        ArgumentCaptor<Trainee2Trainer> relationshipCaptor = ArgumentCaptor.forClass(Trainee2Trainer.class);
        verify(trainee2TrainerDao).createTrainee2Trainer(relationshipCaptor.capture());
        assertSame(trainee, relationshipCaptor.getValue().getTrainee());
        assertSame(trainer, relationshipCaptor.getValue().getTrainer());
        org.mockito.InOrder order = inOrder(trainee2TrainerDao, trainingDao);
        order.verify(trainee2TrainerDao).createTrainee2Trainer(any(Trainee2Trainer.class));
        order.verify(trainingDao).createTraining(any(Training.class));
        verify(trainingDao).createTraining(captor.capture());
        Training submitted = captor.getValue();
        assertSame(trainee, submitted.getTrainee());
        assertSame(trainer, submitted.getTrainer());
        assertSame(type, submitted.getType());
        assertEquals(TRAINING_NAME, submitted.getName());
        assertEquals(TRAINING_DATE, submitted.getDate());
        assertEquals(DURATION, submitted.getDuration());
        assertSame(saved, result);
    }

    @Test
    void createTraining_reusesExistingTraineeTrainerAssignment() {
        //Arrange
        Trainee trainee = new Trainee();
        Trainer trainer = new Trainer();
        TrainingType type = new TrainingType(TYPE_NAME);
        Training saved = new Training(trainee, trainer, TRAINING_NAME, type, TRAINING_DATE, DURATION);
        when(traineeService.getTrainee(TRAINEE_USERNAME)).thenReturn(trainee);
        when(trainerService.getTrainer(TRAINER_USERNAME)).thenReturn(trainer);
        when(trainingTypeDao.findTrainingTypeByName(TYPE_NAME)).thenReturn(Optional.of(type));
        when(trainee2TrainerDao.existsByTraineeAndTrainer(trainee, trainer)).thenReturn(true);
        when(trainingDao.createTraining(any(Training.class))).thenReturn(saved);

        //Act
        Training result = trainingService.createTraining(
                TRAINEE_USERNAME, TRAINER_USERNAME, TRAINING_NAME, TYPE_NAME, TRAINING_DATE, DURATION);

        //Assert
        assertSame(saved, result);
        verify(trainee2TrainerDao).existsByTraineeAndTrainer(trainee, trainer);
        verify(trainee2TrainerDao, never()).createTrainee2Trainer(any(Trainee2Trainer.class));
        verify(trainingDao).createTraining(any(Training.class));
    }

    @Test
    void createTraining_throwsWhenTraineeDoesNotExist() {
        //Arrange
        EntityNotFoundException missingTrainee = new EntityNotFoundException("Trainee");
        when(traineeService.getTrainee(TRAINEE_USERNAME)).thenThrow(missingTrainee);

        //Act
        Executable create = () -> trainingService.createTraining(
                TRAINEE_USERNAME, TRAINER_USERNAME, TRAINING_NAME, TYPE_NAME, TRAINING_DATE, DURATION);

        //Assert
        assertSame(missingTrainee, assertThrows(EntityNotFoundException.class, create));
        verifyNoInteractions(trainerService, trainingTypeDao, trainingDao, trainee2TrainerDao);
    }

    @Test
    void createTraining_throwsWhenTrainerDoesNotExist() {
        //Arrange
        EntityNotFoundException missingTrainer = new EntityNotFoundException("Trainer");
        when(traineeService.getTrainee(TRAINEE_USERNAME)).thenReturn(new Trainee());
        when(trainerService.getTrainer(TRAINER_USERNAME)).thenThrow(missingTrainer);

        //Act
        Executable create = () -> trainingService.createTraining(
                TRAINEE_USERNAME, TRAINER_USERNAME, TRAINING_NAME, TYPE_NAME, TRAINING_DATE, DURATION);

        //Assert
        assertSame(missingTrainer, assertThrows(EntityNotFoundException.class, create));
        verifyNoInteractions(trainingTypeDao, trainingDao, trainee2TrainerDao);
    }

    @Test
    void createTraining_throwsWhenTrainingTypeDoesNotExist() {
        //Arrange
        when(traineeService.getTrainee(TRAINEE_USERNAME)).thenReturn(new Trainee());
        when(trainerService.getTrainer(TRAINER_USERNAME)).thenReturn(new Trainer());
        when(trainingTypeDao.findTrainingTypeByName(UNKNOWN_TYPE)).thenReturn(Optional.empty());

        //Act
        Executable create = () -> trainingService.createTraining(
                TRAINEE_USERNAME, TRAINER_USERNAME, TRAINING_NAME, UNKNOWN_TYPE, TRAINING_DATE, DURATION);

        //Assert
        assertThrows(EntityNotFoundException.class, create);
        verifyNoInteractions(trainingDao, trainee2TrainerDao);
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1})
    void createTraining_rejectsNonPositiveDuration(int duration) {
        //Arrange
        when(traineeService.getTrainee(TRAINEE_USERNAME)).thenReturn(new Trainee());
        when(trainerService.getTrainer(TRAINER_USERNAME)).thenReturn(new Trainer());
        when(trainingTypeDao.findTrainingTypeByName(TYPE_NAME))
                .thenReturn(Optional.of(new TrainingType(TYPE_NAME)));

        //Act
        Executable create = () -> trainingService.createTraining(
                TRAINEE_USERNAME, TRAINER_USERNAME, TRAINING_NAME, TYPE_NAME, TRAINING_DATE, duration);

        //Assert
        assertThrows(IllegalArgumentException.class, create);
        verifyNoInteractions(trainingDao, trainee2TrainerDao);
    }

    @Test
    void getTraining_returnsExistingTraining() {
        //Arrange
        Training training = new Training(new Trainee(), new Trainer(), TRAINING_NAME,
                new TrainingType(TYPE_NAME), TRAINING_DATE, DURATION);
        when(trainingDao.findById(30L)).thenReturn(Optional.of(training));

        //Act
        Training result = trainingService.getTraining(30L);

        //Assert
        assertSame(training, result);
    }

    @Test
    void getTraining_throwsWhenIdDoesNotExist() {
        //Arrange
        when(trainingDao.findById(99L)).thenReturn(Optional.empty());

        //Act
        Executable get = () -> trainingService.getTraining(99L);

        //Assert
        assertThrows(EntityNotFoundException.class, get);
    }

    @Test
    void getTraineesTrainingList_resolvesTrainingTypeAndPassesFiltersToDao() {
        //Arrange
        Trainee trainee = new Trainee();
        TrainingType type = new TrainingType(TYPE_NAME);
        List<Training> expected = List.of(new Training());
        when(traineeService.getTrainee(TRAINEE_USERNAME)).thenReturn(trainee);
        when(trainingTypeDao.findTrainingTypeByName(TYPE_NAME)).thenReturn(Optional.of(type));
        when(trainingDao.findAllTrainingsFromTraineeByCriteria(trainee, FROM, TO, "Luis", type))
                .thenReturn(expected);

        //Act
        List<Training> result = trainingService.getTraineesTrainingList(
                TRAINEE_USERNAME, FROM, TO, "Luis", TYPE_NAME);

        //Assert
        assertEquals(expected, result);
        verify(trainingDao).findAllTrainingsFromTraineeByCriteria(trainee, FROM, TO, "Luis", type);
    }

    @Test
    void getTrainersTrainingList_passesAllFiltersToDao() {
        //Arrange
        Trainer trainer = new Trainer();
        List<Training> expected = List.of(new Training());
        when(trainerService.getTrainer(TRAINER_USERNAME)).thenReturn(trainer);
        when(trainingDao.findAllTrainingsFromTrainersByCriteria(trainer, FROM, TO, "Ana"))
                .thenReturn(expected);

        //Act
        List<Training> result = trainingService.getTrainersTrainingList(TRAINER_USERNAME, FROM, TO, "Ana");

        //Assert
        assertEquals(expected, result);
        verify(trainingDao).findAllTrainingsFromTrainersByCriteria(trainer, FROM, TO, "Ana");
    }

    @ParameterizedTest
    @MethodSource("optionalDates")
    void getTraineesTrainingList_passesOptionalDatesWithoutLookingUpType(LocalDate from, LocalDate to) {
        //Arrange
        Trainee trainee = new Trainee();
        List<Training> expected = List.of(new Training());
        when(traineeService.getTrainee(TRAINEE_USERNAME)).thenReturn(trainee);
        when(trainingDao.findAllTrainingsFromTraineeByCriteria(trainee, from, to, null, null))
                .thenReturn(expected);

        //Act
        List<Training> result = trainingService.getTraineesTrainingList(TRAINEE_USERNAME, from, to, null, null);

        //Assert
        assertEquals(expected, result);
        verify(trainingDao).findAllTrainingsFromTraineeByCriteria(trainee, from, to, null, null);
        verifyNoInteractions(trainingTypeDao);
    }

    @ParameterizedTest
    @MethodSource("optionalDates")
    void getTrainersTrainingList_passesOptionalDatesToDao(LocalDate from, LocalDate to) {
        //Arrange
        Trainer trainer = new Trainer();
        List<Training> expected = List.of(new Training());
        when(trainerService.getTrainer(TRAINER_USERNAME)).thenReturn(trainer);
        when(trainingDao.findAllTrainingsFromTrainersByCriteria(trainer, from, to, null)).thenReturn(expected);

        //Act
        List<Training> result = trainingService.getTrainersTrainingList(TRAINER_USERNAME, from, to, null);

        //Assert
        assertEquals(expected, result);
        verify(trainingDao).findAllTrainingsFromTrainersByCriteria(trainer, from, to, null);
    }

    @Test
    void getTraineesTrainingList_rejectsInvertedDates() {
        //Arrange
        when(traineeService.getTrainee(TRAINEE_USERNAME)).thenReturn(new Trainee());

        //Act
        Executable get = () -> trainingService.getTraineesTrainingList(TRAINEE_USERNAME, TO, FROM, null, null);

        //Assert
        assertThrows(IllegalArgumentException.class, get);
        verifyNoInteractions(trainingDao);
    }

    @Test
    void getTrainersTrainingList_rejectsInvertedDates() {
        //Arrange
        when(trainerService.getTrainer(TRAINER_USERNAME)).thenReturn(new Trainer());

        //Act
        Executable get = () -> trainingService.getTrainersTrainingList(TRAINER_USERNAME, TO, FROM, null);

        //Assert
        assertThrows(IllegalArgumentException.class, get);
        verifyNoInteractions(trainingDao);
    }

    @Test
    void getTraineesTrainingList_rejectsUnknownTrainingType() {
        //Arrange
        when(traineeService.getTrainee(TRAINEE_USERNAME)).thenReturn(new Trainee());
        when(trainingTypeDao.findTrainingTypeByName(UNKNOWN_TYPE)).thenReturn(Optional.empty());

        //Act
        Executable get = () -> trainingService.getTraineesTrainingList(
                TRAINEE_USERNAME, FROM, TO, null, UNKNOWN_TYPE);

        //Assert
        assertThrows(EntityNotFoundException.class, get);
        verifyNoInteractions(trainingDao);
    }

    private static Stream<Arguments> optionalDates() {
        return Stream.of(
                Arguments.of(FROM, null),
                Arguments.of(null, TO),
                Arguments.of(null, null)
        );
    }
}
