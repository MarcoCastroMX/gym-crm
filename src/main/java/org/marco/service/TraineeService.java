package org.marco.service;

import org.marco.tools.IdGenerator;
import org.marco.dto.UpdateTraineeRequest;
import org.marco.model.Trainee;
import org.marco.repository.TraineeDao;
import org.marco.repository.TrainerDao;
import org.marco.tools.PasswordGenerator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Optional;

@Service
public class TraineeService {
    private TraineeDao traineeDao;
    private TrainerDao trainerDao;
    private IdGenerator idGenerator;
    private PasswordGenerator passwordGenerator;

    public Trainee createTrainee(String firstName, String lastName, LocalDate dateOfBirth, String address){
        long id = idGenerator.nextUserId();
        StringBuilder username = new StringBuilder(firstName + "." + lastName);

        if(traineeDao.findByUsername(username.toString()).isPresent() || trainerDao.findByUsername(username.toString()).isPresent()){
            username.append(id);
        }

        Trainee trainee = new Trainee(id,firstName,lastName,username.toString(), passwordGenerator.generatePassword(),dateOfBirth,address);
        return traineeDao.createTrainee(trainee);
    }

    public Trainee updateTrainee(String username, UpdateTraineeRequest updatedTrainee){
        Optional<Trainee> trainee = traineeDao.findByUsername(username);
        if(trainee.isEmpty()){
           throw new RuntimeException("That Username doesn't belong to any Trainee");
        }
        Trainee newTrainee = trainee.get();

        if(updatedTrainee.firstName() != null)
            newTrainee.setFirstName(updatedTrainee.firstName());

        if(updatedTrainee.lastName()!= null)
            newTrainee.setLastName(updatedTrainee.lastName());

        if(updatedTrainee.password()!= null)
            newTrainee.setPassword(updatedTrainee.password());

        if(updatedTrainee.dateOfBirth()!= null)
            newTrainee.setDateOfBirth(updatedTrainee.dateOfBirth());

        if(updatedTrainee.address()!= null)
            newTrainee.setAddress(updatedTrainee.address());

        return traineeDao.updateTrainee(username,newTrainee);
    }

    public void deleteTrainee(String username){
        if(traineeDao.findByUsername(username).isEmpty()){
            throw new RuntimeException("That Username doesn't belong to any Trainee");
        }
        traineeDao.deleteTrainee(username);
    }

    public Trainee getTrainee(String username){
        Optional<Trainee> query = traineeDao.findByUsername(username);
        if(query.isEmpty()){
            throw new RuntimeException("That Username doesn't belong to any Trainee");
        }
        return query.get();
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
    public void setIdGenerator(IdGenerator idGenerator){
        this.idGenerator = idGenerator;
    }

    @Autowired
    public void setPasswordGenerator(PasswordGenerator passwordGenerator){
        this.passwordGenerator = passwordGenerator;
    }
}


