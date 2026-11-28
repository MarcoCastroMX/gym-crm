package org.marco.service;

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

    public Training createTraining(String traineeUsername, String trainerUsername, String name, TrainingType type, LocalDate date, int duration){
        if(traineeDao.findByUsername(traineeUsername).isEmpty() || trainerDao.findByUsername(trainerUsername).isEmpty()){
            throw new RuntimeException("Trainee and Trainer should exists to be assign in a Training");
        }
        long id = idGenerator.nextTrainingId();
        long traineeId = traineeDao.findByUsername(traineeUsername).get().getId();
        long trainerId = trainerDao.findByUsername(trainerUsername).get().getId();

        Training training = new Training(id,traineeId,trainerId,name,type,date,duration);
        return trainingDao.createTraining(training);
    }

    public Training getTraining(long id){
        Optional<Training> query = trainingDao.findById(id);
        if(query.isEmpty()){
            throw new RuntimeException("That id doesn't belong to any Training");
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
