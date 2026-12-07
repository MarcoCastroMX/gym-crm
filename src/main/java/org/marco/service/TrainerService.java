package org.marco.service;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.marco.dto.UpdateTrainerRequest;
import org.marco.exception.EntityNotFoundException;
import org.marco.model.Trainee;
import org.marco.model.Trainer;
import org.marco.model.TrainingType;
import org.marco.model.User;
import org.marco.repository.TrainerDao;
import org.marco.repository.TrainingTypeDao;
import org.marco.tools.PasswordGenerator;
import org.marco.tools.UsernameGenerator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;


@Service
public class TrainerService {
    private UserService userService;
    private TrainerDao trainerDao;
    private TrainingTypeDao trainingTypeDao;

    private static final Logger LOGGER = LogManager.getLogger();

    @Transactional
    public Trainer createTrainer(String firstName, String lastName, String specialization){
        User user = userService.createUser(firstName,lastName);
        Optional<TrainingType> trainingType = trainingTypeDao.findTrainingTypeByName(specialization);
        if(trainingType.isEmpty()){
            throw new EntityNotFoundException("This specialization: " + specialization + " does not exist");
        }
        Trainer trainer = new Trainer(user,trainingType.get());
        Trainer created = trainerDao.createTrainer(trainer);
        LOGGER.info("Trainer created successfully with id: {}", created.getId());
        return created;
    }

    @Transactional
    public Trainer updateTrainer(String username, UpdateTrainerRequest updatedTrainer){
        Trainer trainer = getTrainer(username);

        if(updatedTrainer.firstName() != null){
            if(updatedTrainer.firstName().isBlank()){
                throw new IllegalArgumentException("First name must not be blank");
            }
            LOGGER.debug("Trainer profile update requested: id= {}, field=firstName ",trainer.getId());
            trainer.getUser().setFirstName(updatedTrainer.firstName());
        }

        if(updatedTrainer.lastName()!= null){
            if(updatedTrainer.lastName().isBlank()){
                throw new IllegalArgumentException("Last name must not be blank");
            }
            LOGGER.debug("Trainer profile update requested: id= {}, field=lastName",trainer.getId());
            trainer.getUser().setLastName(updatedTrainer.lastName());
        }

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
    public Trainer changeActiveStatus(String username){
        Trainer trainer = getTrainer(username);
        trainer.getUser().setActive(!trainer.getUser().isActive());
        LOGGER.info("Trainer active status toggled for id: {}; active={}", trainer.getId(), trainer.getUser().isActive());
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
}
