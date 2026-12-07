package org.marco;

import org.marco.auth.AuthenticationService;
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
        if(dateOfBirth != null){
            try {
                LocalDate date = LocalDate.parse(dateOfBirth);
                return traineeService.createTrainee(firstName,lastName,date,address);
            } catch (DateTimeException e){
                throw new RuntimeException("Date format is not valid use YYYY-MM-DD");
            }
        }
        return traineeService.createTrainee(firstName,lastName,null,address);
    }

    public Trainee updateTrainee(String username, String password,String usernameToUpdate, UpdateTraineeRequest newTrainee){
        if(!auth.authorize(username,password)){
            throw new RuntimeException("Invalid Credentials");
        }
        return traineeService.updateTrainee(usernameToUpdate,newTrainee);
    }

    public Trainee changePasswordOfTrainee(String username, String password, String usernameToChange, String newPassword){
        if(!auth.authorize(username,password)){
            throw new RuntimeException("Invalid Credentials");
        }
        return traineeService.changePassword(usernameToChange,newPassword);
    }

    public Trainee changeActiveStatusOfTrainee(String username, String password, String usernameToChange){
        if(!auth.authorize(username,password)){
            throw new RuntimeException("Invalid Credentials");
        }
        return traineeService.changeActiveStatus(usernameToChange);
    }

    public void deleteTrainee(String username, String password, String usernameToDelete){
        if(!auth.authorize(username,password)){
            throw new RuntimeException("Invalid Credentials");
        }
        traineeService.deleteTrainee(usernameToDelete);
    }

    public Trainee getTrainee(String username, String password, String usernameToSearch){
        if(!auth.authorize(username,password)){
            throw new RuntimeException("Invalid Credentials");
        }
        return traineeService.getTrainee(usernameToSearch);
    }

    public List<Training> getTraineesTrainingList(String username, String password,String trainee, String from, String to, String trainerName, String trainingType){
        if(!auth.authorize(username,password)){
            throw new RuntimeException("Invalid Credentials");
        }
        if(trainee == null){
            throw new RuntimeException("Trainee username is required");
        }
        LocalDate fromDate = null;
        if(from != null){
            try {
                fromDate = LocalDate.parse(from);
            } catch (DateTimeException e){
                throw new RuntimeException("Date format is not valid use YYYY-MM-DD");
            }
        }
        LocalDate toDate = null;
        if(to != null){
            try {
                toDate = LocalDate.parse(to);
            } catch (DateTimeException e){
                throw new RuntimeException("Date format is not valid use YYYY-MM-DD");
            }
        }
        return trainingService.getTraineesTrainingList(trainee,fromDate,toDate,trainerName,trainingType);
    }

    public Trainer createTrainer(String firstName, String lastName, String specialization){
        return trainerService.createTrainer(firstName,lastName,specialization);
    }

    public Trainer updateTrainer(String username, String password, String usernameToUpdate, UpdateTrainerRequest updatedTrainer){
        if(!auth.authorize(username,password)){
            throw new RuntimeException("Invalid Credentials");
        }
        return trainerService.updateTrainer(usernameToUpdate,updatedTrainer);
    }

    public Trainer changePasswordOfTrainer(String username, String password, String usernameToChange, String newPassword){
        if(!auth.authorize(username,password)){
            throw new RuntimeException("Invalid Credentials");
        }
        return trainerService.changePassword(usernameToChange,newPassword);
    }

    public Trainer changeActiveStatusOfTrainer(String username, String password, String usernameToChange){
        if(!auth.authorize(username,password)){
            throw new RuntimeException("Invalid Credentials");
        }
        return trainerService.changeActiveStatus(usernameToChange);
    }

    public List<Trainer> getAvailableTrainers(String username, String password, String traineeUsername){
        if(!auth.authorize(username,password)){
            throw new RuntimeException("Invalid Credentials");
        }
        return traineeService.getAvailableTrainers(traineeUsername);
    }

    public List<Trainer> updateTrainersList(String username, String password,String traineeUsername, List<Trainer> updatedTrainerList){
        if(!auth.authorize(username,password)){
            throw new RuntimeException("Invalid Credentials");
        }
        return traineeService.updateTrainersList(traineeUsername,updatedTrainerList);
    }

    public Trainer getTrainer(String username, String password,String usernameToSearch){
        if(!auth.authorize(username,password)){
            throw new RuntimeException("Invalid Credentials");
        }
        return trainerService.getTrainer(usernameToSearch);
    }

    public List<Training> getTrainersTrainingList(String username, String password,String trainer, String from, String to, String traineeName){
        if(!auth.authorize(username,password)){
            throw new RuntimeException("Invalid Credentials");
        }
        if(trainer == null){
            throw new RuntimeException("Trainer username is required");
        }
        LocalDate fromDate = null;
        if(from != null){
            try {
                fromDate = LocalDate.parse(from);
            } catch (DateTimeException e){
                throw new RuntimeException("Date format is not valid use YYYY-MM-DD");
            }
        }
        LocalDate toDate = null;
        if(to != null){
            try {
                toDate = LocalDate.parse(to);
            } catch (DateTimeException e){
                throw new RuntimeException("Date format is not valid use YYYY-MM-DD");
            }
        }
        return trainingService.getTrainersTrainingList(trainer,fromDate,toDate,traineeName);
    }

    public Training createTraining(String username, String password, String traineeUsername, String trainerUsername, String name, String type, String date, int duration){
        if(!auth.authorize(username,password)){
            throw new RuntimeException("Invalid Credentials");
        }
        LocalDate localDate = null;
        try {
            localDate = LocalDate.parse(date);
        } catch (DateTimeException e){
            throw new RuntimeException("Date format is not valid use YYYY-MM-DD");
        }

        return trainingService.createTraining(traineeUsername,trainerUsername,name,type,localDate,duration);
    }

    public Training getTraining(String username, String password, long id){
        if(!auth.authorize(username,password)){
            throw new RuntimeException("Invalid Credentials");
        }
        return trainingService.getTraining(id);
    }
}
