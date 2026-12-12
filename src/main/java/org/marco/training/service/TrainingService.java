package org.marco.training.service;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.marco.trainee.model.Trainee;
import org.marco.trainee2trainer.model.Trainee2Trainer;
import org.marco.exception.EntityNotFoundException;
import org.marco.trainer.model.Trainer;
import org.marco.training.model.Training;
import org.marco.trainingType.model.TrainingType;
import org.marco.training.repository.TrainingDao;
import org.marco.trainee2trainer.repository.Trainee2TrainerDao;
import org.marco.trainingType.repository.TrainingTypeDao;
import org.marco.trainee.service.TraineeService;
import org.marco.trainer.service.TrainerService;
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
    private Trainee2TrainerDao trainee2TrainerDao;

    private static final Logger LOGGER = LogManager.getLogger();

    @Transactional
    public Training createTraining(String traineeUsername, String trainerUsername, String name, String type, LocalDate date, int duration){
        Trainee trainee = traineeService.getTrainee(traineeUsername);
        Trainer trainer = trainerService.getTrainer(trainerUsername);
        Optional<TrainingType> trainingType = trainingTypeDao.findTrainingTypeByName(type);
        if(trainingType.isEmpty()){
            LOGGER.warn("Training creation rejected because training type is unknown");
            throw new EntityNotFoundException("This type: " + type + " does not exist");
        }
        if(duration <= 0 ){
            LOGGER.warn("Training creation rejected because duration must be positive");
            throw new IllegalArgumentException("Duration should be greater than 0");
        }
        if (!trainee2TrainerDao.existsByTraineeAndTrainer(trainee, trainer)) {
            trainee2TrainerDao.createTrainee2Trainer(new Trainee2Trainer(trainee, trainer));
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
        LOGGER.debug("Training found with id: {}", id);
        return query.get();
    }

    public List<Training> getTraineesTrainingList(String username, LocalDate from, LocalDate to, String trainerName, String trainingType){
        Trainee trainee = traineeService.getTrainee(username);
        TrainingType type = null;
        if(from != null && to != null){
            if(from.isAfter(to)){
                throw new IllegalArgumentException("The from date must not be after the to date");
            }
        }
        if(trainingType != null){
            Optional<TrainingType> optionalTrainingType = trainingTypeDao.findTrainingTypeByName(trainingType);
            if(optionalTrainingType.isPresent()){
                type = optionalTrainingType.get();
            }else{
                throw new EntityNotFoundException("Training type " + trainingType);
            }
        }
        List<Training> results = trainingDao.findAllTrainingsFromTraineeByCriteria(trainee,from,to,trainerName,type);
        LOGGER.debug("Trainee training search completed: traineeId={}, results={}, from={}, to={}, trainerFilter={}, typeFilter={}", trainee.getId(), results.size(), from, to, trainerName != null, type != null);
        return results;
    }

    public List<Training> getTrainersTrainingList(String username, LocalDate from, LocalDate to, String traineeName){
        Trainer trainer = trainerService.getTrainer(username);
        if(from != null && to != null){
            if(from.isAfter(to)){
                throw new IllegalArgumentException("The from date must not be after the to date");
            }
        }

        List<Training> results = trainingDao.findAllTrainingsFromTrainersByCriteria(trainer,from,to,traineeName);
        LOGGER.debug("Trainer training search completed: trainerId={}, results={}, from={}, to={}, traineeFilter={}", trainer.getId(), results.size(), from, to, traineeName != null);
        return results;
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

    @Autowired
    public void setTrainee2TrainerDao(Trainee2TrainerDao trainee2TrainerDao) {
        this.trainee2TrainerDao = trainee2TrainerDao;
    }
}
