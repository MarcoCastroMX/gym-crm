package org.marco.service;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.marco.dto.UpdateTraineeRequest;
import org.marco.exception.EntityNotFoundException;
import org.marco.model.Trainee;
import org.marco.model.Trainee2Trainer;
import org.marco.model.Trainer;
import org.marco.model.User;
import org.marco.repository.Trainee2TrainerDao;
import org.marco.repository.TraineeDao;
import org.marco.repository.TrainerDao;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class TraineeService {
    private UserService userService;
    private TraineeDao traineeDao;
    private TrainerDao trainerDao;
    private Trainee2TrainerDao trainee2TrainerDao;

    private static final Logger LOGGER = LogManager.getLogger();

    @Transactional
    public Trainee createTrainee(String firstName, String lastName, LocalDate dateOfBirth, String address){
        User user = userService.createUser(firstName,lastName);
        Trainee trainee = new Trainee(user,dateOfBirth,address);
        Trainee created = traineeDao.createTrainee(trainee);
        LOGGER.info("Trainee created successfully with id: {}",created.getId());
        return created;
    }

    @Transactional
    public Trainee updateTrainee(String username, UpdateTraineeRequest updatedTrainee){
        Trainee newTrainee = getTrainee(username);

        if(updatedTrainee.firstName() != null){
            LOGGER.debug("Trainee profile update requested: id= {}, field=firstName",newTrainee.getId());
            newTrainee.getUser().setFirstName(updatedTrainee.firstName());
        }

        if(updatedTrainee.lastName()!= null){
            LOGGER.debug("Trainee profile update requested: id= {}, field=lastName",newTrainee.getId());
            newTrainee.getUser().setLastName(updatedTrainee.lastName());
        }

        if(updatedTrainee.dateOfBirth()!= null){
            LOGGER.debug("Trainee profile update requested: id= {}, field=dateOfBirth",newTrainee.getId());
            newTrainee.setDateOfBirth(updatedTrainee.dateOfBirth());
        }

        if(updatedTrainee.address()!= null){
            LOGGER.debug("Trainee profile update requested: id= {}, field=address",newTrainee.getId());
            newTrainee.setAddress(updatedTrainee.address());
        }

        LOGGER.info("Trainee updated correctly with id: {}", newTrainee.getId());
        return newTrainee;
    }

    @Transactional
    public Trainee changePassword(String username, String newPassword){
        if(newPassword == null || newPassword.isEmpty()){
            LOGGER.warn("Value for new password is not accepted");
            throw new RuntimeException("Password");
        }
        Trainee trainee = getTrainee(username);
        trainee.getUser().setPassword(newPassword);
        return trainee;
    }

    @Transactional
    public Trainee changeActiveStatus(String username){
        Trainee trainee = getTrainee(username);
        trainee.getUser().setActive(!trainee.getUser().isActive());
        return trainee;
    }

    @Transactional
    public void deleteTrainee(String username){
        Trainee trainee = getTrainee(username);
        List<Trainee2Trainer> relations = trainee2TrainerDao.findAllRelationshipsFromTrainee(trainee);
        for(Trainee2Trainer relation :relations){
            trainee2TrainerDao.deleteTrainee2Trainer(relation);
        }
        long id = traineeDao.deleteTrainee(trainee);
        LOGGER.info("Trainee deleted correctly with id: {}",id);
    }

    @Transactional(readOnly = true)
    public Trainee getTrainee(String username){
        Optional<Trainee> query = traineeDao.findByUsername(username);
        if(query.isEmpty()){
            LOGGER.warn("Trainee not found during lookup");
            throw new EntityNotFoundException("Trainee");
        }
        LOGGER.info("Trainee found with id: {}",query.get().getId());
        return query.get();
    }

    public List<Trainer> getAvailableTrainers(String username){
        Trainee trainee = getTrainee(username);
        List<Trainer> freeTrainers = trainerDao.getAllActiveTrainers();
        List<Trainee2Trainer> relations = trainee2TrainerDao.findAllRelationshipsFromTrainee(trainee);

        for(Trainee2Trainer relation : relations){
            freeTrainers.removeIf(trainer -> {
                return trainer.getId().equals(relation.getTrainer().getId());
            });
        }
        return freeTrainers;
    }

    @Transactional
    public List<Trainer> updateTrainersList(String username, List<Trainer> newTrainers){
        if(newTrainers == null){
            throw new RuntimeException("The trainers list can not be null");
        }
        Trainee trainee = getTrainee(username);
        List<Trainer> trainers = new ArrayList<>();
        if(!newTrainers.isEmpty()){
            for(Trainer t :newTrainers){
                Optional<Trainer> trainer = trainerDao.findByUsername(t.getUser().getUsername());
                if(trainer.isEmpty()){
                    throw new RuntimeException("The trainer " + t.getUser().getUsername() + " does not exist in db");
                }
                if(!trainers.contains(trainer.get())){
                    trainers.add(trainer.get());
                }
            }
        }
        List<Trainer> trainerList = new ArrayList<>(trainers);
        List<Trainee2Trainer> relations = trainee2TrainerDao.findAllRelationshipsFromTrainee(trainee);
        for(Trainee2Trainer relation : relations){
            if(!trainers.contains(relation.getTrainer())){
                trainee2TrainerDao.deleteTrainee2Trainer(relation);
            }else{
                trainers.remove(relation.getTrainer());
            }
        }
        for(Trainer trainer: trainers){
            Trainee2Trainer trainee2Trainer = new Trainee2Trainer(trainee,trainer);
            trainee2TrainerDao.createTrainee2Trainer(trainee2Trainer);
        }

        return trainerList;
    }

    @Autowired
    public void setUserService(UserService userService){
        this.userService = userService;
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
    public void setTrainee2TrainerDao(Trainee2TrainerDao trainee2TrainerDao){
        this.trainee2TrainerDao =trainee2TrainerDao;
    }
}


