package org.marco;

import org.marco.auth.AuthenticationService;
import org.marco.exception.AuthenticationException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.marco.dto.UpdateTraineeRequest;
import org.marco.dto.UpdateTrainerRequest;
import org.marco.model.Trainee;
import org.marco.model.Trainer;
import org.marco.model.Training;
import org.marco.model.TrainingType;
import org.marco.service.TraineeService;
import org.marco.service.TrainerService;
import org.marco.service.TrainingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.List;

@Component
public class GymFacade {
    private static final Logger LOGGER = LogManager.getLogger(GymFacade.class);
    private final TraineeService traineeService;
    private final TrainerService trainerService;
    private final TrainingService trainingService;
    private final AuthenticationService auth;

    @Autowired
    public GymFacade(TraineeService traineeService, TrainerService trainerService, TrainingService trainingService, AuthenticationService auth){
        this.traineeService = traineeService;
        this.trainerService = trainerService;
        this.trainingService = trainingService;
        this.auth = auth;
    }

    public Trainee createTrainee(String firstName, String lastName, String dateOfBirth, String address){
        if(firstName == null || firstName.isBlank()){
            LOGGER.warn("Trainee creation rejected: firstName is required");
            throw new IllegalArgumentException("First name is required in a Trainee profile");
        }
        if(lastName == null || lastName.isBlank()){
            LOGGER.warn("Trainee creation rejected: lastName is required");
            throw new IllegalArgumentException("Last name is required in a Trainee profile");
        }
        if(dateOfBirth != null){
            try {
                LocalDate date = LocalDate.parse(dateOfBirth);
                return traineeService.createTrainee(firstName,lastName,date,address);
            } catch (DateTimeException e){
                LOGGER.warn("Trainee creation rejected: dateOfBirth has invalid format");
                throw new IllegalArgumentException("Date format is not valid; use YYYY-MM-DD", e);
            }
        }
        return traineeService.createTrainee(firstName,lastName,null,address);
    }

    public Trainee updateTrainee(String username, String password,String usernameToUpdate, UpdateTraineeRequest newTrainee){
        if(!auth.authorize(username,password)){
            throw new AuthenticationException();
        }
        if(usernameToUpdate == null || usernameToUpdate.isBlank()){
            throw new IllegalArgumentException("Trainee username is required for the update");
        }
        if(newTrainee == null){
            throw new IllegalArgumentException("Trainee update request is required");
        }
        return traineeService.updateTrainee(usernameToUpdate,newTrainee);
    }

    public Trainee changePasswordOfTrainee(String username, String password, String usernameToChange, String newPassword){
        if(!auth.authorize(username,password)){
            throw new AuthenticationException();
        }
        return traineeService.changePassword(usernameToChange,newPassword);
    }

    public Trainee changeActiveStatusOfTrainee(String username, String password, String usernameToChange){
        if(!auth.authorize(username,password)){
            throw new AuthenticationException();
        }
        return traineeService.changeActiveStatus(usernameToChange);
    }

    public void deleteTrainee(String username, String password, String usernameToDelete){
        if(!auth.authorize(username,password)){
            throw new AuthenticationException();
        }
        traineeService.deleteTrainee(usernameToDelete);
    }

    public Trainee getTrainee(String username, String password, String usernameToSearch){
        if(!auth.authorize(username,password)){
            throw new AuthenticationException();
        }
        return traineeService.getTrainee(usernameToSearch);
    }

    public List<Training> getTraineesTrainingList(String username, String password,String trainee, String from, String to, String trainerName, String trainingType){
        if(!auth.authorize(username,password)){
            throw new AuthenticationException();
        }
        if(trainee == null){
            LOGGER.warn("Trainee training search rejected: username is required");
            throw new IllegalArgumentException("Trainee username is required");
        }
        LocalDate fromDate = null;
        if(from != null){
            try {
                fromDate = LocalDate.parse(from);
            } catch (DateTimeException e){
                LOGGER.warn("Trainee training search rejected: from date has invalid format");
                throw new IllegalArgumentException("Date format is not valid; use YYYY-MM-DD", e);
            }
        }
        LocalDate toDate = null;
        if(to != null){
            try {
                toDate = LocalDate.parse(to);
            } catch (DateTimeException e){
                LOGGER.warn("Trainee training search rejected: to date has invalid format");
                throw new IllegalArgumentException("Date format is not valid; use YYYY-MM-DD", e);
            }
        }
        return trainingService.getTraineesTrainingList(trainee,fromDate,toDate,trainerName,trainingType);
    }

    public Trainer createTrainer(String firstName, String lastName, String specialization){
        if(firstName == null || firstName.isBlank()){
            LOGGER.warn("Trainer creation rejected: firstName is required");
            throw new IllegalArgumentException("First name is required in a Trainer profile");
        }
        if(lastName == null || lastName.isBlank()){
            LOGGER.warn("Trainer creation rejected: lastName is required");
            throw new IllegalArgumentException("Last name is required in a Trainer profile");
        }
        if(specialization == null || specialization.isBlank()){
            LOGGER.warn("Trainer creation rejected: specialization is required");
            throw new IllegalArgumentException("Specialization is required in a Trainer profile");
        }
        return trainerService.createTrainer(firstName,lastName,specialization);
    }

    public Trainer updateTrainer(String username, String password, String usernameToUpdate, UpdateTrainerRequest updatedTrainer){
        if(!auth.authorize(username,password)){
            throw new AuthenticationException();
        }
        if(usernameToUpdate == null || usernameToUpdate.isBlank()){
            throw new IllegalArgumentException("Trainer username is required for the update");
        }
        if(updatedTrainer == null){
            throw new IllegalArgumentException("Trainer update request is required");
        }
        return trainerService.updateTrainer(usernameToUpdate,updatedTrainer);
    }

    public Trainer changePasswordOfTrainer(String username, String password, String usernameToChange, String newPassword){
        if(!auth.authorize(username,password)){
            throw new AuthenticationException();
        }
        return trainerService.changePassword(usernameToChange,newPassword);
    }

    public Trainer changeActiveStatusOfTrainer(String username, String password, String usernameToChange){
        if(!auth.authorize(username,password)){
            throw new AuthenticationException();
        }
        return trainerService.changeActiveStatus(usernameToChange);
    }

    public List<Trainer> getAvailableTrainers(String username, String password, String traineeUsername){
        if(!auth.authorize(username,password)){
            throw new AuthenticationException();
        }
        return traineeService.getAvailableTrainers(traineeUsername);
    }

    public List<Trainer> updateTrainersList(String username, String password,String traineeUsername, List<Trainer> updatedTrainerList){
        if(!auth.authorize(username,password)){
            throw new AuthenticationException();
        }
        if(traineeUsername == null || traineeUsername.isBlank()){
            LOGGER.warn("Training creation rejected: trainee username is required");
            throw new IllegalArgumentException("Trainee username is required to update the trainers list");
        }
        return traineeService.updateTrainersList(traineeUsername,updatedTrainerList);
    }

    public Trainer getTrainer(String username, String password,String usernameToSearch){
        if(!auth.authorize(username,password)){
            throw new AuthenticationException();
        }
        return trainerService.getTrainer(usernameToSearch);
    }

    public List<Training> getTrainersTrainingList(String username, String password,String trainer, String from, String to, String traineeName){
        if(!auth.authorize(username,password)){
            throw new AuthenticationException();
        }
        if(trainer == null){
            throw new IllegalArgumentException("Trainer username is required");
        }
        LocalDate fromDate = null;
        if(from != null){
            try {
                fromDate = LocalDate.parse(from);
            } catch (DateTimeException e){
                LOGGER.warn("Trainer training search rejected: from date has invalid format");
                throw new IllegalArgumentException("Date format is not valid; use YYYY-MM-DD", e);
            }
        }
        LocalDate toDate = null;
        if(to != null){
            try {
                toDate = LocalDate.parse(to);
            } catch (DateTimeException e){
                LOGGER.warn("Trainer training search rejected: to date has invalid format");
                throw new IllegalArgumentException("Date format is not valid; use YYYY-MM-DD", e);
            }
        }
        return trainingService.getTrainersTrainingList(trainer,fromDate,toDate,traineeName);
    }

    public Training createTraining(String username, String password, String traineeUsername, String trainerUsername, String name, String type, String date, int duration){
        if(!auth.authorize(username,password)){
            throw new AuthenticationException();
        }
        if(traineeUsername == null || traineeUsername.isBlank()){
            throw new IllegalArgumentException("Trainee is required in Training");
        }
        if(trainerUsername == null || trainerUsername.isBlank()){
            LOGGER.warn("Training creation rejected: trainer username is required");
            throw new IllegalArgumentException("Trainer is required in Training");
        }
        if(name == null || name.isBlank()){
            LOGGER.warn("Training creation rejected: name is required");
            throw new IllegalArgumentException("Name is required in Training");
        }
        if(type == null || type.isBlank()){
            LOGGER.warn("Training creation rejected: type is required");
            throw new IllegalArgumentException("Type is required in Training");
        }
        if(date == null || date.isBlank()){
            LOGGER.warn("Training creation rejected: date is required");
            throw new IllegalArgumentException("Date is required in Training");
        }

        LocalDate localDate = null;
        try {
            localDate = LocalDate.parse(date);
        } catch (DateTimeException e){
            LOGGER.warn("Training creation rejected: date has invalid format");
            throw new IllegalArgumentException("Date format is not valid; use YYYY-MM-DD", e);
        }

        return trainingService.createTraining(traineeUsername,trainerUsername,name,type,localDate,duration);
    }

    public Training getTraining(String username, String password, long id){
        if(!auth.authorize(username,password)){
            throw new AuthenticationException();
        }
        return trainingService.getTraining(id);
    }
}
