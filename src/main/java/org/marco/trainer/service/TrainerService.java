package org.marco.trainer.service;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.marco.trainee2trainer.model.Trainee2Trainer;
import org.marco.trainee2trainer.repository.Trainee2TrainerDao;
import org.marco.trainer.dto.UpdateTrainerRequest;
import org.marco.exception.EntityNotFoundException;
import org.marco.trainer.model.Trainer;
import org.marco.trainingType.model.TrainingType;
import org.marco.user.dto.CreatedUser;
import org.marco.user.model.User;
import org.marco.trainer.repository.TrainerDao;
import org.marco.trainingType.repository.TrainingTypeDao;
import org.marco.user.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;


@Service
public class TrainerService {
    private UserService userService;
    private TrainerDao trainerDao;
    private TrainingTypeDao trainingTypeDao;
    private Trainee2TrainerDao trainee2TrainerDao;


    private static final Logger LOGGER = LogManager.getLogger();

    @Transactional
    public CreatedUser createTrainer(String firstName, String lastName, String specialization){
        CreatedUser createdUser = userService.createUser(firstName,lastName);
        Optional<TrainingType> trainingType = trainingTypeDao.findTrainingTypeByName(specialization);
        if(trainingType.isEmpty()){
            throw new EntityNotFoundException("This specialization: " + specialization + " does not exist");
        }
        Trainer trainer = new Trainer(createdUser.user(),trainingType.get());
        Trainer created = trainerDao.createTrainer(trainer);
        LOGGER.info("Trainer created successfully with id: {}", created.getId());
        return createdUser;
    }

    @Transactional
    public Trainer updateTrainer(String username, UpdateTrainerRequest updatedTrainer){
        Trainer trainer = getTrainer(username);

        LOGGER.debug("Trainer profile update requested: id= {}, field=firstName ",trainer.getId());
        trainer.getUser().setFirstName(updatedTrainer.firstName());

        LOGGER.debug("Trainer profile update requested: id= {}, field=lastName",trainer.getId());
        trainer.getUser().setLastName(updatedTrainer.lastName());

        LOGGER.debug("Trainer profile update requested: id= {}, field=isActive",trainer.getId());
        trainer.getUser().setActive(updatedTrainer.isActive());

        LOGGER.info("Trainer updated correctly with id: {}",trainer.getId());
        return trainer;
    }

    @Transactional
    public Trainer changePassword(String username, String newPassword){
        if(newPassword == null || newPassword.isEmpty()){
            LOGGER.warn("Value for new password is not accepted");
            throw new IllegalArgumentException("Password must not be empty");
        }
        Trainer trainer = getTrainer(username);
        trainer.getUser().setPassword(newPassword);
        LOGGER.info("Trainer password changed for id: {}", trainer.getId());
        return trainer;
    }

    @Transactional
    public Trainer changeActiveStatus(String username, Boolean newStatus){
        Trainer trainer = getTrainer(username);
        trainer.getUser().setActive(newStatus);
        LOGGER.info("Trainer active status changed for id: {}; active={}", trainer.getId(), trainer.getUser().isActive());
        return trainer;
    }

    public Trainer getTrainer(String username){
        Optional<Trainer> query = trainerDao.findByUsername(username);
        if(query.isEmpty()){
            LOGGER.warn("Trainer not found during lookup");
            throw new EntityNotFoundException("Trainer");
        }
        LOGGER.debug("Trainer found with id: {}",query.get().getId());
        return query.get();
    }

    public List<Trainee2Trainer> getAllTraineesFromTrainer(Trainer trainer){
        return trainee2TrainerDao.findAllRelationshipsFromTrainer(trainer);
    }

    @Autowired
    public void setUserService(UserService userService){
        this.userService = userService;
    }

    @Autowired
    public void setTrainerDao(TrainerDao trainerDao){
        this.trainerDao = trainerDao;
    }

    @Autowired
    public void setTrainingTypeDao(TrainingTypeDao trainingTypeDao){this.trainingTypeDao = trainingTypeDao;}

    @Autowired
    public void setTrainee2TrainerDao(Trainee2TrainerDao trainee2TrainerDao){
        this.trainee2TrainerDao =trainee2TrainerDao;
    }
}
