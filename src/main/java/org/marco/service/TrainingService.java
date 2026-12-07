package org.marco.service;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.marco.model.Trainee;
import org.marco.exception.EntityNotFoundException;
import org.marco.model.Trainer;
import org.marco.model.Training;
import org.marco.model.TrainingType;
import org.marco.repository.TrainingDao;
import org.marco.repository.TrainingTypeDao;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class TrainingService {
    private TraineeService traineeService;
    private TrainerService trainerService;
    private TrainingDao trainingDao;
    private TrainingTypeDao trainingTypeDao;

    private static final Logger LOGGER = LogManager.getLogger();

    @Transactional
    public Training createTraining(String traineeUsername, String trainerUsername, String name, String type, LocalDate date, int duration){
        Trainee trainee = traineeService.getTrainee(traineeUsername);
        Trainer trainer = trainerService.getTrainer(trainerUsername);
        Optional<TrainingType> trainingType = trainingTypeDao.findTrainingTypeByName(type);
        if(trainingType.isEmpty()){
            throw new EntityNotFoundException("This type: " + type + " does not exist");
        }
        if(date == null){
            throw new RuntimeException("Date is required");
        }
        if(duration <= 0 ){
            throw new RuntimeException("Duration should be greater than 0");
        }
        Training training = new Training(trainee,trainer,name,trainingType.get(),date,duration);
        Training created = trainingDao.createTraining(training);
        LOGGER.info("Training created successfully with id: {}", created.getId());
        return created;
    }

    public Training getTraining(long id){
        Optional<Training> query = trainingDao.findById(id);
        if(query.isEmpty()){
            LOGGER.warn("Training not found: id={}", id);
            throw new EntityNotFoundException("Training");
        }
        return query.get();
    }

    public List<Training> getTraineesTrainingList(String username, LocalDate from, LocalDate to, String trainerName, String trainingType){
        Trainee trainee = traineeService.getTrainee(username);
        TrainingType type = null;
        if(from != null && to != null){
            if(from.isAfter(to)){
                throw new RuntimeException("The \"from\" date is after the \"to\" date.\n");
            }
        }
        if(trainingType != null){
            Optional<TrainingType> optionalTrainingType = trainingTypeDao.findTrainingTypeByName(trainingType);
            if(optionalTrainingType.isPresent()){
                type = optionalTrainingType.get();
            }else{
                throw new RuntimeException("The desired Training Type does not exist");
            }
        }
        return trainingDao.findAllTrainingsFromTraineeByCriteria(trainee,from,to,trainerName,type);
    }
    public List<Training> getTrainersTrainingList(String username, LocalDate from, LocalDate to, String traineeName){
        Trainer trainer = trainerService.getTrainer(username);
        if(from != null && to != null){
            if(from.isAfter(to)){
                throw new RuntimeException("The \"from\" date is after the \"to\" date.\n");
            }
        }

        return trainingDao.findAllTrainingsFromTrainersByCriteria(trainer,from,to,traineeName);
    }

    @Autowired
    public void setTraineeService(TraineeService traineeService){
        this.traineeService = traineeService;
    }

    @Autowired
    public void setTrainerService(TrainerService trainerService){
        this.trainerService = trainerService;
    }

    @Autowired
    public void setTrainingDao(TrainingDao trainingDao){
        this.trainingDao = trainingDao;
    }

    @Autowired
    public void setTrainingTypeDao(TrainingTypeDao trainingTypeDao){
        this.trainingTypeDao = trainingTypeDao;
    }
}
