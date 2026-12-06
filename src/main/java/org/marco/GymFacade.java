package org.marco;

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

@Component
public class GymFacade {
    private final TraineeService traineeService;
    private final TrainerService trainerService;
    private final TrainingService trainingService;

    @Autowired
    public GymFacade(TraineeService traineeService, TrainerService trainerService, TrainingService trainingService){
        this.traineeService = traineeService;
        this.trainerService = trainerService;
        this.trainingService = trainingService;
    }

    public Trainee createTrainee(String firstName, String lastName, String dateOfBirth, String address){
        try {
            LocalDate date = LocalDate.parse(dateOfBirth);
            return traineeService.createTrainee(firstName,lastName,date,address);
        } catch (DateTimeException e){
            throw new RuntimeException("Date format is not valid use YYYY-MM-DD");
        }
    }

    public Trainee updateTrainee(String username, UpdateTraineeRequest newTrainee){
        return traineeService.updateTrainee(username,newTrainee);
    }

    public void deleteTrainee(String username){
        traineeService.deleteTrainee(username);
    }

    public Trainee getTrainee(String username){
        return traineeService.getTrainee(username);
    }

    public Trainer createTrainer(String firstName, String lastName, String specialization){
        return trainerService.createTrainer(firstName,lastName,new TrainingType(specialization));
    }

    public Trainer updateTrainer(String username, UpdateTrainerRequest updatedTrainer){
        return trainerService.updateTrainer(username,updatedTrainer);
    }

    public Trainer getTrainer(String username){
        return trainerService.getTrainer(username);
    }

    public Training createTraining(String traineeUsername, String trainerUsername, String name, String type, String date, int duration){
        String[] array = date.split("-");
        int year = Integer.parseInt(array[0]);
        int month = Integer.parseInt(array[1]);
        int day = Integer.parseInt(array[2]);
        return trainingService.createTraining(traineeUsername,trainerUsername,name,new TrainingType(type),LocalDate.of(year,month,day),duration);
    }

    public Training getTraining(long id){
        return trainingService.getTraining(id);
    }
}
