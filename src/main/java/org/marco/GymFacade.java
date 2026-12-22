package org.marco;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.marco.auth.AuthenticationService;
import org.marco.monitoring.metrics.TrainingMetrics;
import org.marco.exception.AuthorizationException;
import org.marco.revokedToken.service.RevokedTokenService;
import org.marco.trainee.dto.TraineeAndRelationsDTO;
import org.marco.trainee.dto.UpdateTraineeRequest;
import org.marco.trainee2trainer.model.Trainee2Trainer;
import org.marco.trainer.dto.TrainerAndRelationsDTO;
import org.marco.trainer.dto.UpdateTrainerRequest;
import org.marco.exception.AuthenticationException;
import org.marco.trainee.model.Trainee;
import org.marco.trainer.model.Trainer;
import org.marco.training.dto.RegisterTrainingRequest;
import org.marco.training.model.Training;
import org.marco.trainee.service.TraineeService;
import org.marco.trainer.service.TrainerService;
import org.marco.training.service.TrainingService;
import org.marco.trainingType.model.TrainingType;
import org.marco.trainingType.service.TrainingTypeService;
import org.marco.user.dto.CreatedUser;
import org.marco.user.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Component
public class GymFacade {
    private static final Logger LOGGER = LogManager.getLogger(GymFacade.class);
    private static final String DATE_FORMAT_MESSAGE = "Date format is not valid; use YYYY-MM-DD";

    private final TraineeService traineeService;
    private final TrainerService trainerService;
    private final TrainingService trainingService;
    private final UserService userService;
    private final AuthenticationService auth;
    private final TrainingMetrics metrics;
    private final RevokedTokenService revokedTokenService;

    @Autowired
    public GymFacade(TraineeService traineeService, TrainerService trainerService,
                     TrainingService trainingService, UserService userService, AuthenticationService auth, TrainingMetrics metrics, RevokedTokenService revokedTokenService) {
        this.traineeService = traineeService;
        this.trainerService = trainerService;
        this.trainingService = trainingService;
        this.userService = userService;
        this.auth = auth;
        this.metrics = metrics;
        this.revokedTokenService = revokedTokenService;
    }

    public CreatedUser createTrainee(String firstName, String lastName, String dateOfBirth, String address) {
        requireNonBlank(firstName, "Trainee creation", "firstName", "First name is required in a Trainee profile");
        requireNonBlank(lastName, "Trainee creation", "lastName", "Last name is required in a Trainee profile");
        LocalDate birthDate = parseOptionalDate(dateOfBirth, "Trainee creation", "dateOfBirth");
        return traineeService.createTrainee(firstName, lastName, birthDate, address);
    }

    public CreatedUser createTrainer(String firstName, String lastName, String specialization) {
        requireNonBlank(firstName, "Trainer creation", "firstName", "First name is required in a Trainer profile");
        requireNonBlank(lastName, "Trainer creation", "lastName", "Last name is required in a Trainer profile");
        requireNonBlank(specialization, "Trainer creation", "specialization", "Specialization is required in a Trainer profile");
        return trainerService.createTrainer(firstName, lastName, specialization);
    }

    public void changeUserPassword(String subject, String newPassword){
        requireNonBlank(newPassword,"User change password","new password","New password is required");
        userService.changeUserPassword(subject, newPassword);
    }

    public TraineeAndRelationsDTO getTraineeProfile(String subject, String usernameToSearch) {
        requireNonBlank(usernameToSearch, "Trainee search", "username", "Trainee username is required for the search");
        requireAuthorization(subject,usernameToSearch);

        Trainee trainee = traineeService.getTrainee(usernameToSearch);
        List<Trainee2Trainer> relations = traineeService.getAllTrainersFromTrainee(trainee);

        return new TraineeAndRelationsDTO(trainee,relations);
    }

    @Transactional
    public TraineeAndRelationsDTO updateTraineeProfile(Jwt token, String usernameToUpdate, UpdateTraineeRequest newTrainee) {
        requireNonBlank(usernameToUpdate, "Trainee update", "username", "Trainee username is required for the update");
        requireAuthorization(token.getSubject(), usernameToUpdate);
        requirePresent(newTrainee, "Trainee update", "request", "Trainee update request is required");

        Trainee trainee = traineeService.updateTrainee(usernameToUpdate, newTrainee);

        if(!trainee.getUser().isActive()){
            revokedTokenService.revokedToken(token.getId(), Date.from(token.getExpiresAt()));
        }

        List<Trainee2Trainer> relations = traineeService.getAllTrainersFromTrainee(trainee);

        return new TraineeAndRelationsDTO(trainee,relations);
    }

    public void deleteTrainee(String subject, String usernameToDelete) {
        requireAuthorization(subject, usernameToDelete);
        traineeService.deleteTrainee(usernameToDelete);
    }

    public TrainerAndRelationsDTO getTrainerProfile(String subject, String usernameToSearch) {
        requireNonBlank(usernameToSearch, "Trainer search", "username", "Trainer username is required for the search");
        requireAuthorization(subject, usernameToSearch);

        Trainer trainer = trainerService.getTrainer(usernameToSearch);
        List<Trainee2Trainer> relations = trainerService.getAllTraineesFromTrainer(trainer);

        return new TrainerAndRelationsDTO(trainer,relations);
    }

    @Transactional
    public TrainerAndRelationsDTO updateTrainerProfile(Jwt token, String usernameToUpdate, UpdateTrainerRequest newTrainer) {
        requireNonBlank(usernameToUpdate, "Trainer update", "username", "Trainer username is required for the update");
        requireAuthorization(token.getSubject(), usernameToUpdate);
        requirePresent(newTrainer, "Trainer update", "request", "Trainer update request is required");

        Trainer trainer = trainerService.updateTrainer(usernameToUpdate, newTrainer);

        if(!trainer.getUser().isActive()){
            revokedTokenService.revokedToken(token.getId(), Date.from(token.getExpiresAt()));
        }

        List<Trainee2Trainer> relations = trainerService.getAllTraineesFromTrainer(trainer);

        return new TrainerAndRelationsDTO(trainer,relations);
    }

    public List<Trainer> getAvailableTrainers(String subject, String traineeUsername) {
        requireAuthorization(subject, traineeUsername);
        return traineeService.getAvailableTrainers(traineeUsername);
    }

    public List<Trainer> updateTrainersList(String subject, String traineeUsername, List<String> updatedTrainerList) {
        requireNonBlank(traineeUsername, "Trainer assignment update", "traineeUsername", "Trainee username is required to update the trainers list");
        requireAuthorization(subject, traineeUsername);

        return traineeService.updateTrainersList(traineeUsername, updatedTrainerList);
    }

    public Training createTraining(String subject, RegisterTrainingRequest trainingRequest) {
        requirePresent(trainingRequest,"Training create","request","Training creation request is required");

        if (!subject.equals(trainingRequest.traineeUsername()) && !subject.equals(trainingRequest.trainerUsername())) {
            throw new AuthorizationException("You are not allowed to create this training.");
        }

        Training training =  trainingService.createTraining(trainingRequest.traineeUsername(), trainingRequest.trainerUsername(), trainingRequest.name(), trainingRequest.type(), trainingRequest.date(), trainingRequest.duration());
        metrics.recordTrainingCreated();
        return training;
    }

    public List<Training> getTraineesTrainingList(String subject, String trainee, String from, String to, String trainerName, String trainingType) {
        requirePresent(trainee, "Trainee training search", "username", "Trainee username is required");
        requireAuthorization(subject, trainee);

        LocalDate fromDate = parseOptionalDate(from, "Trainee training search", "from");
        LocalDate toDate = parseOptionalDate(to, "Trainee training search", "to");

        return metrics.timeTraineeTrainingHistory(() ->
            trainingService.getTraineesTrainingList(trainee, fromDate, toDate, trainerName, trainingType));
    }

    public List<Training> getTrainersTrainingList(String subject, String trainer, String from, String to, String traineeName) {
        requirePresent(trainer, "Trainer training search", "username", "Trainer username is required");
        requireAuthorization(subject, trainer);

        LocalDate fromDate = parseOptionalDate(from, "Trainer training search", "from");
        LocalDate toDate = parseOptionalDate(to, "Trainer training search", "to");

        return trainingService.getTrainersTrainingList(trainer, fromDate, toDate, traineeName);
    }

    @Transactional
    public Trainee changeActiveStatusOfTrainee(Jwt token, String usernameToChange, Boolean newStatus) {
        requireAuthorization(token.getSubject(), usernameToChange);
        requirePresent(newStatus,"Change Trainee status","isActive","New active status is required");

        Trainee trainee = traineeService.changeActiveStatus(usernameToChange,newStatus);

        if(!trainee.getUser().isActive()){
            revokedTokenService.revokedToken(token.getId(), Date.from(token.getExpiresAt()));
        }

        return trainee;
    }

    @Transactional
    public Trainer changeActiveStatusOfTrainer(Jwt token, String usernameToChange,Boolean newStatus) {
        requireAuthorization(token.getSubject(), usernameToChange);
        requirePresent(newStatus,"Change Trainer status","isActive","New active status is required");

        Trainer trainer = trainerService.changeActiveStatus(usernameToChange,newStatus);

        if(!trainer.getUser().isActive()){
            revokedTokenService.revokedToken(token.getId(), Date.from(token.getExpiresAt()));
        }

        return trainer;
    }

    public Training getTraining(String username, String password, long id) {
        requireAuthentication(username, password);
        return trainingService.getTraining(id);
    }

    private void requireAuthentication(String username, String password) {
        if (!auth.authorize(username, password)) {
            throw new AuthenticationException();
        }
    }

    private void requireNonBlank(String value, String operation, String field, String message) {
        if (value == null || value.isBlank()) {
            LOGGER.warn("{} rejected: {} is required", operation, field);
            throw new IllegalArgumentException(message);
        }
    }

    private void requirePresent(Object value, String operation, String field, String message) {
        if (value == null) {
            LOGGER.warn("{} rejected: {} is required", operation, field);
            throw new IllegalArgumentException(message);
        }
    }

    private LocalDate parseOptionalDate(String value, String operation, String field) {
        if (value == null) {
            return null;
        }
        try {
            return LocalDate.parse(value);
        } catch (DateTimeParseException e) {
            LOGGER.warn("{} rejected: {} has invalid date format", operation, field);
            throw new IllegalArgumentException(DATE_FORMAT_MESSAGE, e);
        }
    }

    private void requireAuthorization(String subject, String pathVariable){
        if(!subject.equals(pathVariable)){
            throw new AuthorizationException("You are not allowed to access this profile.");
        }
    }
}
