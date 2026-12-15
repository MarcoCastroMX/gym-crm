package org.marco.config;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.marco.trainee.dto.UpdateTraineeRequest;
import org.marco.trainer.dto.UpdateTrainerRequest;
import org.marco.training.dto.RegisterTrainingRequest;

import java.time.LocalDate;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RequestValidationTest {
    private static final LocalDate TRAINING_DATE = LocalDate.of(2026, 1, 1);
    private static ValidatorFactory factory;
    private static Validator validator;

    @BeforeAll
    static void setUpValidator() {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @AfterAll
    static void closeFactory() {
        factory.close();
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" "})
    void traineeUpdate_rejectsMissingNames(String invalid) {
        assertInvalidField("firstName", new UpdateTraineeRequest(invalid, "Lopez", null, null, true));
        assertInvalidField("lastName", new UpdateTraineeRequest("Ana", invalid, null, null, true));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" "})
    void trainerUpdate_rejectsMissingNames(String invalid) {
        assertInvalidField("firstName", new UpdateTrainerRequest(invalid, "Perez", null, true));
        assertInvalidField("lastName", new UpdateTrainerRequest("Luis", invalid, null, true));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" "})
    void trainingRegistration_rejectsMissingTextFields(String invalid) {
        assertInvalidField("traineeUsername", new RegisterTrainingRequest(invalid, "Luis.Perez", "Morning yoga", "Yoga", TRAINING_DATE, 60));
        assertInvalidField("trainerUsername", new RegisterTrainingRequest("Ana.Lopez", invalid, "Morning yoga", "Yoga", TRAINING_DATE, 60));
        assertInvalidField("name", new RegisterTrainingRequest("Ana.Lopez", "Luis.Perez", invalid, "Yoga", TRAINING_DATE, 60));
        assertInvalidField("type", new RegisterTrainingRequest("Ana.Lopez", "Luis.Perez", "Morning yoga", invalid, TRAINING_DATE, 60));
    }

    @Test
    void trainingRegistration_rejectsMissingDateAndDuration() {
        assertInvalidField("date", new RegisterTrainingRequest("Ana.Lopez", "Luis.Perez", "Morning yoga", "Yoga", null, 60));
        assertInvalidField("duration", new RegisterTrainingRequest("Ana.Lopez", "Luis.Perez", "Morning yoga", "Yoga", TRAINING_DATE, null));
    }

    @Test
    void traineeUpdate_acceptsValidRequest() {
        //Arrange
        UpdateTraineeRequest request = new UpdateTraineeRequest("Ana", "Lopez", null, null, true);

        //Act
        Set<ConstraintViolation<UpdateTraineeRequest>> violations = validator.validate(request);

        //Assert
        assertTrue(violations.isEmpty(), violations::toString);
    }

    @Test
    void trainerUpdate_acceptsValidRequest() {
        //Arrange
        UpdateTrainerRequest request = new UpdateTrainerRequest("Luis", "Perez", null, false);

        //Act
        Set<ConstraintViolation<UpdateTrainerRequest>> violations = validator.validate(request);

        //Assert
        assertTrue(violations.isEmpty(), violations::toString);
    }

    @Test
    void trainingRegistration_acceptsValidRequest() {
        //Arrange
        RegisterTrainingRequest request = new RegisterTrainingRequest(
                "Ana.Lopez", "Luis.Perez", "Morning yoga", "Yoga", TRAINING_DATE, 60);

        //Act
        Set<ConstraintViolation<RegisterTrainingRequest>> violations = validator.validate(request);

        //Assert
        assertTrue(violations.isEmpty(), violations::toString);
    }

    @Test
    void traineeUpdate_rejectsMissingActiveStatus() {
        UpdateTraineeRequest request = new UpdateTraineeRequest("Ana", "Lopez", null, null, null);

        assertInvalidField("isActive", request);
    }

    @Test
    void trainerUpdate_rejectsMissingActiveStatus() {
        UpdateTrainerRequest request = new UpdateTrainerRequest("Luis", "Perez", null, null);

        assertInvalidField("isActive", request);
    }

    private static <T> void assertInvalidField(String field, T request) {
        Set<String> violations = validator.validate(request).stream()
                .map(ConstraintViolation::getPropertyPath)
                .map(Object::toString)
                .collect(Collectors.toSet());
        assertEquals(Set.of(field), violations);
    }
}
