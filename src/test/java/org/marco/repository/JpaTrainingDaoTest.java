package org.marco.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.PersistenceException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.marco.TestPersistenceJPAConfig;
import org.marco.trainee.model.Trainee;
import org.marco.trainer.model.Trainer;
import org.marco.training.model.Training;
import org.marco.training.repository.JpaTrainingDao;
import org.marco.trainingType.model.TrainingType;
import org.marco.user.model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

@SpringJUnitConfig(TestPersistenceJPAConfig.class)
@Transactional
class JpaTrainingDaoTest {

    private static final LocalDate FROM = LocalDate.of(2026, 1, 10);
    private static final LocalDate TO = LocalDate.of(2026, 1, 20);

    @PersistenceContext private EntityManager em;
    @Autowired private JpaTrainingDao trainingDao;

    @Test
    void createTraining_persistsTrainingAndReferences() {
        //Arrange
        TrainingType type = persistType("yoga");
        Trainee trainee = persistTrainee("Ana", "Lopez", "Ana.Lopez");
        Trainer trainer = persistTrainer("Jorge", "Santos", "Jorge.Santos", type);
        Training training = new Training(trainee, trainer, "Strength", type, FROM, 45);

        //Act
        Training saved = trainingDao.createTraining(training);
        em.flush();
        Long trainingId = saved.getId();
        Long traineeId = trainee.getId();
        Long trainerId = trainer.getId();
        Long typeId = type.getId();
        em.clear();
        Training persisted = em.find(Training.class, trainingId);

        //Assert
        assertNotNull(trainingId);
        assertEquals("Strength", persisted.getName());
        assertEquals(FROM, persisted.getDate());
        assertEquals(45, persisted.getDuration());
        assertEquals(traineeId, persisted.getTrainee().getId());
        assertEquals(trainerId, persisted.getTrainer().getId());
        assertEquals(typeId, persisted.getType().getId());
    }

    @Test
    void findById_returnsMatchingTraining() {
        //Arrange
        TrainingType type = persistType("yoga");
        Trainee trainee = persistTrainee("Ana", "Lopez", "Ana.Lopez");
        Trainer trainer = persistTrainer("Jorge", "Santos", "Jorge.Santos", type);
        Training expected = persistTraining(trainee, trainer, "Session", type, FROM, 30);
        em.flush();
        Long expectedId = expected.getId();
        em.clear();

        //Act
        Optional<Training> result = trainingDao.findById(expectedId);

        //Assert
        assertTrue(result.isPresent());
        assertEquals(expectedId, result.orElseThrow().getId());
    }

    @Test
    void findById_returnsEmptyWhenIdDoesNotExist() {
        //Arrange
        TrainingType type = persistType("yoga");
        Trainee trainee = persistTrainee("Ana", "Lopez", "Ana.Lopez");
        Trainer trainer = persistTrainer("Jorge", "Santos", "Jorge.Santos", type);
        persistTraining(trainee, trainer, "Existing", type, FROM, 30);
        em.flush();

        //Act
        Optional<Training> result = trainingDao.findById(Long.MAX_VALUE);

        //Assert
        assertTrue(result.isEmpty());
    }

    @ParameterizedTest(name = "trainee criteria: {0}")
    @MethodSource("traineeCriteriaScenarios")
    void findAllTrainingsFromTraineeByCriteria_appliesOptionalFilters(CriteriaScenario scenario) {
        //Arrange
        CriteriaFixture fixture = createCriteriaFixture();
        em.flush();
        em.clear();
        Trainee target = em.find(Trainee.class, fixture.targetTraineeId());
        TrainingType yoga = em.find(TrainingType.class, fixture.yogaId());
        LocalDate from = scenario.from() ? FROM : null;
        LocalDate to = scenario.to() ? TO : null;
        String trainerName = scenario.name() ? "AN" : null;
        TrainingType type = scenario.type() ? yoga : null;

        //Act
        List<Training> result = trainingDao.findAllTrainingsFromTraineeByCriteria(
                target, from, to, trainerName, type);

        //Assert
        assertEquals(scenario.expectedLabels().stream().map(fixture.trainingIds()::get).sorted().toList(),
                result.stream().map(Training::getId).sorted().toList());
    }

    @ParameterizedTest(name = "trainer criteria: {0}")
    @MethodSource("trainerCriteriaScenarios")
    void findAllTrainingsFromTrainerByCriteria_appliesOptionalFilters(CriteriaScenario scenario) {
        //Arrange
        CriteriaFixture fixture = createCriteriaFixture();
        em.flush();
        em.clear();
        Trainer target = em.find(Trainer.class, fixture.targetTrainerId());
        LocalDate from = scenario.from() ? FROM : null;
        LocalDate to = scenario.to() ? TO : null;
        String traineeName = scenario.name() ? "AR" : null;

        //Act
        List<Training> result = trainingDao.findAllTrainingsFromTrainersByCriteria(
                target, from, to, traineeName);

        //Assert
        assertEquals(scenario.expectedLabels().stream().map(fixture.trainingIds()::get).sorted().toList(),
                result.stream().map(Training::getId).sorted().toList());
    }

    @Test
    void findAllTrainingsFromTraineeByCriteria_rejectsNullTrainee() {
        //Arrange / Act / Assert
        assertThrows(IllegalArgumentException.class,
                () -> trainingDao.findAllTrainingsFromTraineeByCriteria(null, null, null, null, null));
    }

    @Test
    void findAllTrainingsFromTrainerByCriteria_rejectsNullTrainer() {
        //Arrange / Act / Assert
        assertThrows(IllegalArgumentException.class,
                () -> trainingDao.findAllTrainingsFromTrainersByCriteria(null, null, null, null));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1})
    void createTraining_rejectsNonPositiveDuration(int duration) {
        //Arrange
        TrainingType type = persistType("yoga");
        Trainee trainee = persistTrainee("Ana", "Lopez", "Ana.Lopez");
        Trainer trainer = persistTrainer("Jorge", "Santos", "Jorge.Santos", type);
        Training invalid = new Training(trainee, trainer, "Invalid", type, FROM, duration);

        //Act / Assert
        assertThrows(PersistenceException.class, () -> {
            trainingDao.createTraining(invalid);
            em.flush();
        });
    }

    private static Stream<Arguments> traineeCriteriaScenarios() {
        return Stream.of(
                Arguments.of(new CriteriaScenario("no optional filters", false, false, false, false,
                        List.of("before", "start", "end", "after", "firstNameMatch", "lastNameMatch", "otherType"))),
                Arguments.of(new CriteriaScenario("from only", true, false, false, false,
                        List.of("start", "end", "after", "firstNameMatch", "lastNameMatch", "otherType"))),
                Arguments.of(new CriteriaScenario("to only", false, true, false, false,
                        List.of("before", "start", "end", "firstNameMatch", "lastNameMatch", "otherType"))),
                Arguments.of(new CriteriaScenario("name only", false, false, true, false,
                        List.of("firstNameMatch", "lastNameMatch"))),
                Arguments.of(new CriteriaScenario("type only", false, false, false, true,
                        List.of("before", "start", "end", "after", "firstNameMatch", "lastNameMatch"))),
                Arguments.of(new CriteriaScenario("all filters", true, true, true, true,
                        List.of("firstNameMatch", "lastNameMatch")))
        );
    }

    private static Stream<Arguments> trainerCriteriaScenarios() {
        return Stream.of(
                Arguments.of(new CriteriaScenario("no optional filters", false, false, false, false,
                        List.of("before", "start", "end", "after", "otherType", "otherTraineeLast", "otherTraineeFirst"))),
                Arguments.of(new CriteriaScenario("from only", true, false, false, false,
                        List.of("start", "end", "after", "otherType", "otherTraineeLast", "otherTraineeFirst"))),
                Arguments.of(new CriteriaScenario("to only", false, true, false, false,
                        List.of("before", "start", "end", "otherType", "otherTraineeLast", "otherTraineeFirst"))),
                Arguments.of(new CriteriaScenario("name only", false, false, true, false,
                        List.of("otherTraineeLast", "otherTraineeFirst"))),
                Arguments.of(new CriteriaScenario("all filters", true, true, true, false,
                        List.of("otherTraineeLast", "otherTraineeFirst")))
        );
    }

    private CriteriaFixture createCriteriaFixture() {
        TrainingType yoga = persistType("yoga");
        TrainingType fitness = persistType("fitness");
        Trainee targetTrainee = persistTrainee("Ana", "Lopez", "Ana.Lopez");
        Trainee otherLastName = persistTrainee("Mario", "Garcia", "Mario.Garcia");
        Trainee otherFirstName = persistTrainee("Mark", "Jones", "Mark.Jones");
        Trainer targetTrainer = persistTrainer("Jorge", "Smith", "Jorge.Smith", yoga);
        Trainer firstNameMatch = persistTrainer("Andres", "Mora", "Andres.Mora", yoga);
        Trainer lastNameMatch = persistTrainer("Luis", "Sanchez", "Luis.Sanchez", yoga);
        Map<String, Long> ids = new HashMap<>();

        addTraining(ids, "before", targetTrainee, targetTrainer, "Prep", yoga, FROM.minusDays(1));
        addTraining(ids, "start", targetTrainee, targetTrainer, "Strength", yoga, FROM);
        addTraining(ids, "end", targetTrainee, targetTrainer, "Cardio", yoga, TO);
        addTraining(ids, "after", targetTrainee, targetTrainer, "Cooldown", yoga, TO.plusDays(1));
        addTraining(ids, "firstNameMatch", targetTrainee, firstNameMatch, "First match", yoga, FROM.plusDays(2));
        addTraining(ids, "lastNameMatch", targetTrainee, lastNameMatch, "Last match", yoga, FROM.plusDays(3));
        addTraining(ids, "otherType", targetTrainee, targetTrainer, "Different type", fitness, FROM.plusDays(2));
        addTraining(ids, "otherTraineeLast", otherLastName, targetTrainer, "Other trainee last", yoga, FROM.plusDays(2));
        addTraining(ids, "otherTraineeFirst", otherFirstName, targetTrainer, "Other trainee first", yoga, FROM.plusDays(2));
        return new CriteriaFixture(targetTrainee.getId(), targetTrainer.getId(), yoga.getId(), ids);
    }

    private void addTraining(Map<String, Long> ids, String label, Trainee trainee, Trainer trainer,
                             String name, TrainingType type, LocalDate date) {
        Training training = persistTraining(trainee, trainer, name, type, date, 30);
        ids.put(label, training.getId());
    }

    private TrainingType persistType(String name) {
        TrainingType type = new TrainingType(name);
        em.persist(type);
        return type;
    }

    private Trainee persistTrainee(String firstName, String lastName, String username) {
        User user = new User(firstName, lastName, username, "TestPass01");
        em.persist(user);
        Trainee trainee = new Trainee(user, LocalDate.of(1995, 1, 1), "Address");
        em.persist(trainee);
        return trainee;
    }

    private Trainer persistTrainer(String firstName, String lastName, String username, TrainingType type) {
        User user = new User(firstName, lastName, username, "TestPass01");
        em.persist(user);
        Trainer trainer = new Trainer(user, type);
        em.persist(trainer);
        return trainer;
    }

    private Training persistTraining(Trainee trainee, Trainer trainer, String name,
                                     TrainingType type, LocalDate date, int duration) {
        Training training = new Training(trainee, trainer, name, type, date, duration);
        em.persist(training);
        return training;
    }

    private record CriteriaScenario(String label, boolean from, boolean to, boolean name, boolean type,
                                    List<String> expectedLabels) {
        @Override public String toString() { return label; }
    }

    private record CriteriaFixture(Long targetTraineeId, Long targetTrainerId, Long yogaId,
                                   Map<String, Long> trainingIds) {}
}
