package org.marco.trainee.service;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.marco.revokedToken.model.RevokedToken;
import org.marco.revokedToken.service.RevokedTokenService;
import org.marco.trainee.dto.UpdateTraineeRequest;
import org.marco.exception.EntityNotFoundException;
import org.marco.exception.InactiveTrainerException;
import org.marco.trainee.model.Trainee;
import org.marco.trainee2trainer.model.Trainee2Trainer;
import org.marco.trainer.model.Trainer;
import org.marco.user.dto.CreatedUser;
import org.marco.user.model.User;
import org.marco.trainee2trainer.repository.Trainee2TrainerDao;
import org.marco.trainee.repository.TraineeDao;
import org.marco.trainer.repository.TrainerDao;
import org.marco.user.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.oauth2.jwt.Jwt;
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
    public CreatedUser createTrainee(String firstName, String lastName, LocalDate dateOfBirth, String address){
        CreatedUser createdUserDto = userService.createUser(firstName,lastName);
        Trainee trainee = new Trainee(createdUserDto.user(),dateOfBirth,address);
        Trainee created = traineeDao.createTrainee(trainee);
        LOGGER.info("Trainee created successfully with id: {}",created.getId());
        return createdUserDto;
    }

    @Transactional
    public Trainee updateTrainee(String username, UpdateTraineeRequest updatedTrainee){
        Trainee newTrainee = getTrainee(username);

        LOGGER.debug("Trainee profile update requested: id= {}, field=firstName",newTrainee.getId());
        newTrainee.getUser().setFirstName(updatedTrainee.firstName());

        LOGGER.debug("Trainee profile update requested: id= {}, field=lastName",newTrainee.getId());
        newTrainee.getUser().setLastName(updatedTrainee.lastName());

        if(updatedTrainee.dateOfBirth()!= null){
            LOGGER.debug("Trainee profile update requested: id= {}, field=dateOfBirth",newTrainee.getId());
            newTrainee.setDateOfBirth(updatedTrainee.dateOfBirth());
        }

        if(updatedTrainee.address()!= null){
            LOGGER.debug("Trainee profile update requested: id= {}, field=address",newTrainee.getId());
            newTrainee.setAddress(updatedTrainee.address());
        }

        LOGGER.debug("Trainee profile update requested: id= {}, field=isActive",newTrainee.getId());
        newTrainee.getUser().setActive(updatedTrainee.isActive());

        LOGGER.info("Trainee updated correctly with id: {}", newTrainee.getId());
        return newTrainee;
    }

    @Transactional
    public Trainee changePassword(String username, String newPassword){
        if(newPassword == null || newPassword.isEmpty()){
            LOGGER.warn("Value for new password is not accepted");
            throw new IllegalArgumentException("Password must not be empty");
        }
        Trainee trainee = getTrainee(username);
        trainee.getUser().setPassword(newPassword);
        LOGGER.info("Trainee password changed for id: {}", trainee.getId());
        return trainee;
    }

    @Transactional
    public Trainee changeActiveStatus(String username, Boolean newStatus){
        Trainee trainee = getTrainee(username);
        trainee.getUser().setActive(newStatus);
        LOGGER.info("Trainee active status changed for id: {}; active={}", trainee.getId(), trainee.getUser().isActive());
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
        LOGGER.debug("Trainee found with id: {}",query.get().getId());
        return query.get();
    }

    public List<Trainer> getAvailableTrainers(String username){
        Trainee trainee = getTrainee(username);
        List<Trainer> freeTrainers = new ArrayList<>(trainerDao.getAllActiveTrainers());
        List<Trainee2Trainer> relations = trainee2TrainerDao.findAllRelationshipsFromTrainee(trainee);

        for(Trainee2Trainer relation : relations){
            freeTrainers.removeIf(trainer -> {
                return trainer.getId().equals(relation.getTrainer().getId());
            });
        }
        LOGGER.debug("Available trainers found for trainee id {}: {}", trainee.getId(), freeTrainers.size());
        return freeTrainers;
    }

    @Transactional
    public List<Trainer> updateTrainersList(String username, List<String> newTrainers){
        if(newTrainers == null){
            throw new IllegalArgumentException("The trainers list cannot be null");
        }
        Trainee trainee = getTrainee(username);
        List<Trainer> trainers = new ArrayList<>();
        if(!newTrainers.isEmpty()){
            for(String trainerUsername :newTrainers){
                Optional<Trainer> trainer = trainerDao.findByUsername(trainerUsername);
                if(trainer.isEmpty()){
                    throw new EntityNotFoundException("Trainer " + trainerUsername);
                }
                if(!trainer.get().getUser().isActive()){
                    throw new InactiveTrainerException(trainerUsername);
                }
                if(!trainers.contains(trainer.get())){
                    trainers.add(trainer.get());
                }
            }
        }
        List<Trainer> trainerList = new ArrayList<>(trainers);
        List<Trainee2Trainer> relations = trainee2TrainerDao.findAllRelationshipsFromTrainee(trainee);
        int removed = 0;
        int added = 0;
        for(Trainee2Trainer relation : relations){
            if(!trainers.contains(relation.getTrainer())){
                trainee2TrainerDao.deleteTrainee2Trainer(relation);
                removed++;
            }else{
                trainers.remove(relation.getTrainer());
            }
        }
        for(Trainer trainer: trainers){
            Trainee2Trainer trainee2Trainer = new Trainee2Trainer(trainee,trainer);
            trainee2TrainerDao.createTrainee2Trainer(trainee2Trainer);
            added++;
        }

        LOGGER.info("Trainer assignments updated for trainee id {}: added={}, removed={}, total={}", trainee.getId(), added, removed, trainerList.size());
        return trainerList;
    }

    public List<Trainee2Trainer> getAllTrainersFromTrainee(String username){
        Trainee trainee = getTrainee(username);
        return trainee2TrainerDao.findAllRelationshipsFromTrainee(trainee);
    }

    public List<Trainee2Trainer> getAllTrainersFromTrainee(Trainee trainee){
        return trainee2TrainerDao.findAllRelationshipsFromTrainee(trainee);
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


