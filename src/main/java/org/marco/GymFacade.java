package org.marco;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.marco.auth.AuthenticationService;
import org.marco.trainee.dto.TraineeAndRelationsDTO;
import org.marco.trainee.dto.UpdateTraineeRequest;
import org.marco.trainee2trainer.model.Trainee2Trainer;
import org.marco.trainer.dto.TrainerAndRelationsDTO;
import org.marco.trainer.dto.UpdateTrainerRequest;
import org.marco.exception.AuthenticationException;
import org.marco.trainee.model.Trainee;
import org.marco.trainer.model.Trainer;
import org.marco.training.model.Training;
import org.marco.trainee.service.TraineeService;
import org.marco.trainer.service.TrainerService;
import org.marco.training.service.TrainingService;
import org.marco.user.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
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

    @Autowired
    public GymFacade(TraineeService traineeService, TrainerService trainerService,
                     TrainingService trainingService, UserService userService, AuthenticationService auth) {
        this.traineeService = traineeService;
        this.trainerService = trainerService;
        this.trainingService = trainingService;
        this.userService = userService;
        this.auth = auth;
    }

    public Trainee createTrainee(String firstName, String lastName, String dateOfBirth, String address) {
        requireNonBlank(firstName, "Trainee creation", "firstName", "First name is required in a Trainee profile");
        requireNonBlank(lastName, "Trainee creation", "lastName", "Last name is required in a Trainee profile");
        LocalDate birthDate = parseOptionalDate(dateOfBirth, "Trainee creation", "dateOfBirth");
        return traineeService.createTrainee(firstName, lastName, birthDate, address);
    }

    public Trainer createTrainer(String firstName, String lastName, String specialization) {
        requireNonBlank(firstName, "Trainer creation", "firstName", "First name is required in a Trainer profile");
        requireNonBlank(lastName, "Trainer creation", "lastName", "Last name is required in a Trainer profile");
        requireNonBlank(specialization, "Trainer creation", "specialization", "Specialization is required in a Trainer profile");
        return trainerService.createTrainer(firstName, lastName, specialization);
    }

    public void changeUserPassword(String username,String password,String newPassword){
        requireAuthentication(username,password);
        requireNonBlank(newPassword,"User change password","new password","New password is required");
        userService.changeUserPassword(username, newPassword);
    }

    public TraineeAndRelationsDTO getTraineeProfile(String username, String password, String usernameToSearch) {
        requireAuthentication(username, password);
        requireNonBlank(usernameToSearch, "Trainee search", "username", "Trainee username is required for the search");

        Trainee trainee = traineeService.getTrainee(usernameToSearch);
        List<Trainee2Trainer> relations = traineeService.getAllTrainersFromTrainee(trainee);

        return new TraineeAndRelationsDTO(trainee,relations);
    }

    public TraineeAndRelationsDTO updateTraineeProfile(String username, String password, String usernameToUpdate, UpdateTraineeRequest newTrainee) {
        requireAuthentication(username, password);
        requireNonBlank(usernameToUpdate, "Trainee update", "username", "Trainee username is required for the update");
        requirePresent(newTrainee, "Trainee update", "request", "Trainee update request is required");

        Trainee trainee = traineeService.updateTrainee(usernameToUpdate, newTrainee);
        List<Trainee2Trainer> relations = traineeService.getAllTrainersFromTrainee(trainee);

        return new TraineeAndRelationsDTO(trainee,relations);
    }

    public void deleteTrainee(String username, String password, String usernameToDelete) {
        requireAuthentication(username, password);
        traineeService.deleteTrainee(usernameToDelete);
    }

    public TrainerAndRelationsDTO getTrainerProfile(String username, String password, String usernameToSearch) {
        requireAuthentication(username, password);
        requireNonBlank(usernameToSearch, "Trainer search", "username", "Trainer username is required for the search");

        Trainer trainer = trainerService.getTrainer(usernameToSearch);
        List<Trainee2Trainer> relations = trainerService.getAllTraineesFromTrainer(trainer);

        return new TrainerAndRelationsDTO(trainer,relations);
    }

    public TrainerAndRelationsDTO updateTrainerProfile(String username, String password, String usernameToUpdate, UpdateTrainerRequest newTrainer) {
        requireAuthentication(username, password);
        requireNonBlank(usernameToUpdate, "Trainer update", "username", "Trainer username is required for the update");
        requirePresent(newTrainer, "Trainer update", "request", "Trainer update request is required");

        Trainer trainer = trainerService.updateTrainer(usernameToUpdate, newTrainer);
        List<Trainee2Trainer> relations = trainerService.getAllTraineesFromTrainer(trainer);

        return new TrainerAndRelationsDTO(trainer,relations);
    }

    public List<Trainer> getAvailableTrainers(String username, String password, String traineeUsername) {
        requireAuthentication(username, password);
        return traineeService.getAvailableTrainers(traineeUsername);
    }

    public List<Trainer> updateTrainersList(String username, String password, String traineeUsername, List<String> updatedTrainerList) {
        requireAuthentication(username, password);
        requireNonBlank(traineeUsername, "Trainer assignment update", "traineeUsername", "Trainee username is required to update the trainers list");

        return traineeService.updateTrainersList(traineeUsername, updatedTrainerList);
    }










    public Trainee changePasswordOfTrainee(String username, String password, String usernameToChange, String newPassword) {
        requireAuthentication(username, password);
        return traineeService.changePassword(usernameToChange, newPassword);
    }

    public Trainee changeActiveStatusOfTrainee(String username, String password, String usernameToChange) {
        requireAuthentication(username, password);
        return traineeService.changeActiveStatus(usernameToChange);
    }


    public List<Training> getTraineesTrainingList(String username, String password, String trainee,
                                                  String from, String to, String trainerName, String trainingType) {
        requireAuthentication(username, password);
        requirePresent(trainee, "Trainee training search", "username", "Trainee username is required");
        LocalDate fromDate = parseOptionalDate(from, "Trainee training search", "from");
        LocalDate toDate = parseOptionalDate(to, "Trainee training search", "to");
        return trainingService.getTraineesTrainingList(trainee, fromDate, toDate, trainerName, trainingType);
    }



    public Trainer updateTrainer(String username, String password, String usernameToUpdate,
                                 UpdateTrainerRequest updatedTrainer) {
        requireAuthentication(username, password);
        requireNonBlank(usernameToUpdate, "Trainer update", "username", "Trainer username is required for the update");
        requirePresent(updatedTrainer, "Trainer update", "request", "Trainer update request is required");
        return trainerService.updateTrainer(usernameToUpdate, updatedTrainer);
    }

    public Trainer changePasswordOfTrainer(String username, String password, String usernameToChange, String newPassword) {
        requireAuthentication(username, password);
        return trainerService.changePassword(usernameToChange, newPassword);
    }

    public Trainer changeActiveStatusOfTrainer(String username, String password, String usernameToChange) {
        requireAuthentication(username, password);
        return trainerService.changeActiveStatus(usernameToChange);
    }

    public List<Training> getTrainersTrainingList(String username, String password, String trainer,
                                                   String from, String to, String traineeName) {
        requireAuthentication(username, password);
        requirePresent(trainer, "Trainer training search", "username", "Trainer username is required");
        LocalDate fromDate = parseOptionalDate(from, "Trainer training search", "from");
        LocalDate toDate = parseOptionalDate(to, "Trainer training search", "to");
        return trainingService.getTrainersTrainingList(trainer, fromDate, toDate, traineeName);
    }

    public Training createTraining(String username, String password, String traineeUsername, String trainerUsername,
                                   String name, String type, String date, int duration) {
        requireAuthentication(username, password);
        requireNonBlank(traineeUsername, "Training creation", "traineeUsername", "Trainee is required in Training");
        requireNonBlank(trainerUsername, "Training creation", "trainerUsername", "Trainer is required in Training");
        requireNonBlank(name, "Training creation", "name", "Name is required in Training");
        requireNonBlank(type, "Training creation", "type", "Type is required in Training");
        requireNonBlank(date, "Training creation", "date", "Date is required in Training");
        LocalDate trainingDate = parseOptionalDate(date, "Training creation", "date");
        return trainingService.createTraining(traineeUsername, trainerUsername, name, type, trainingDate, duration);
    }

    public Training getTraining(String username, String password, long id) {
        requireAuthentication(username, password);
        return trainingService.getTraining(id);
    }

    public List<Trainee2Trainer> getAllTrainersFromTrainee(String username, String password, String traineeUsername){
        requireAuthentication(username,password);
        requireNonBlank(traineeUsername,"Get Trainers","username","Username is required");
        return traineeService.getAllTrainersFromTrainee(traineeUsername);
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
}
