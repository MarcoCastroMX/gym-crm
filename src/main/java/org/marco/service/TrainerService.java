package org.marco.service;

import org.marco.tools.IdGenerator;
import org.marco.dto.UpdateTrainerRequest;
import org.marco.model.Trainer;
import org.marco.model.TrainingType;
import org.marco.repository.TraineeDao;
import org.marco.repository.TrainerDao;
import org.marco.tools.PasswordGenerator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;


@Service
public class TrainerService {
    private TrainerDao trainerDao;
    private TraineeDao traineeDao;
    private IdGenerator idGenerator;
    private PasswordGenerator passwordGenerator;

    public Trainer createTrainer(String firstName, String lastName, TrainingType specialization){
        long id = idGenerator.nextUserId();
        StringBuilder username = new StringBuilder(firstName + "." + lastName);

        if(trainerDao.findByUsername(username.toString()).isPresent() || traineeDao.findByUsername(username.toString()).isPresent()){
            username.append(id);
        }

        Trainer trainer = new Trainer(id,firstName,lastName,username.toString(),passwordGenerator.generatePassword(), specialization);
        return trainerDao.createTrainer(trainer);
    }

    public Trainer updateTrainer(String username, UpdateTrainerRequest updatedTrainer){
        Optional<Trainer> trainer = trainerDao.findByUsername(username);
        if(trainer.isEmpty()){
            throw new RuntimeException("That Username doesn't belong to any Trainer");
        }
        Trainer newTrainer = trainer.get();

        if(updatedTrainer.firstName() != null)
            newTrainer.setFirstName(updatedTrainer.firstName());

        if(updatedTrainer.lastName()!= null)
            newTrainer.setLastName(updatedTrainer.lastName());

        if(updatedTrainer.password()!= null)
            newTrainer.setPassword(updatedTrainer.password());

        if(updatedTrainer.specialization()!= null)
            newTrainer.setSpecialization(updatedTrainer.specialization());

        return trainerDao.updateTrainer(username,newTrainer);
    }

    public Trainer getTrainer(String username){
        Optional<Trainer> query = trainerDao.findByUsername(username);
        if(query.isEmpty()){
            throw new RuntimeException("That Username doesn't belong to any Trainer");
        }
        return query.get();
    }

    @Autowired
    public void setTrainerDao(TrainerDao trainerDao){
        this.trainerDao = trainerDao;
    }

    @Autowired
    public void setTraineeDao(TraineeDao traineeDao){
        this.traineeDao = traineeDao;
    }

    @Autowired
    public void setIdGenerator(IdGenerator idGenerator){
        this.idGenerator = idGenerator;
    }

    @Autowired
    public void setPasswordGenerator(PasswordGenerator passwordGenerator){
        this.passwordGenerator = passwordGenerator;
    }

}
