package org.marco.service;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.core.LogEvent;
import org.marco.model.Trainee;
import org.marco.exception.EntityNotFoundException;
import org.marco.model.Trainer;
import org.marco.tools.IdGenerator;
import org.marco.model.Training;
import org.marco.model.TrainingType;
import org.marco.repository.TraineeDao;
import org.marco.repository.TrainerDao;
import org.marco.repository.TrainingDao;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Optional;

@Service
public class TrainingService {
    private IdGenerator idGenerator;
    private TraineeDao traineeDao;
    private TrainerDao trainerDao;
    private TrainingDao trainingDao;

    private static final Logger LOGGER = LogManager.getLogger();

    public Training createTraining(String traineeUsername, String trainerUsername, String name, TrainingType type, LocalDate date, int duration){
        Optional<Trainee> traineeOptional = traineeDao.findByUsername(traineeUsername);
        Optional<Trainer> trainerOptional = trainerDao.findByUsername(trainerUsername);
        if( traineeOptional.isEmpty() || trainerOptional.isEmpty()){
            if(traineeOptional.isEmpty()){
                LOGGER.warn("Trainee should exists to be assign in a Training");
            }
            if(trainerOptional.isEmpty()){
                LOGGER.warn("Trainer should exists to be assign in a Training");
            }
            throw new EntityNotFoundException(traineeOptional.isEmpty() ? "Trainee" : "Trainer");
        }
        long id = idGenerator.nextTrainingId();
        long traineeId = traineeOptional.get().getId();
        long trainerId = trainerOptional.get().getId();

        Training training = new Training(id,traineeId,trainerId,name,type,date,duration);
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

    @Autowired
    public void setIdGenerator(IdGenerator idGenerator){
        this.idGenerator = idGenerator;
    }

    @Autowired
    public void setTraineeDao(TraineeDao traineeDao){
        this.traineeDao = traineeDao;
    }

    @Autowired
    public void setTrainerDao(TrainerDao trainerDao){
        this.trainerDao = trainerDao;
    }

    @Autowired
    public void setTrainingDao(TrainingDao trainingDao){
        this.trainingDao = trainingDao;
    }
}
