package org.marco.service;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.marco.tools.IdGenerator;
import org.marco.dto.UpdateTrainerRequest;
import org.marco.exception.EntityNotFoundException;
import org.marco.model.Trainer;
import org.marco.model.TrainingType;
import org.marco.repository.TrainerDao;
import org.marco.tools.PasswordGenerator;
import org.marco.tools.UsernameGenerator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;


@Service
public class TrainerService {
    private TrainerDao trainerDao;
    private UsernameGenerator usernameGenerator;
    private IdGenerator idGenerator;
    private PasswordGenerator passwordGenerator;

    private static final Logger LOGGER = LogManager.getLogger();

    public Trainer createTrainer(String firstName, String lastName, TrainingType specialization){
        long id = idGenerator.nextUserId();
        String username = usernameGenerator.generateValidUsername(firstName,lastName);
        Trainer trainer = new Trainer(id,firstName,lastName,username.toString(),passwordGenerator.generatePassword(), specialization);
        Trainer created = trainerDao.createTrainer(trainer);
        LOGGER.info("Trainer created successfully with id: {}", created.getId());
        return created;
    }

    public Trainer updateTrainer(String username, UpdateTrainerRequest updatedTrainer){
        Optional<Trainer> trainer = trainerDao.findByUsername(username);
        if(trainer.isEmpty()){
            LOGGER.warn("Trainer not found during update");
            throw new EntityNotFoundException("Trainer");
        }
        Trainer newTrainer = trainer.get();

        if(updatedTrainer.firstName() != null){
            LOGGER.debug("Trainer profile update requested: id= {}, field=firstName ",newTrainer.getId());
            newTrainer.setFirstName(updatedTrainer.firstName());
        }

        if(updatedTrainer.lastName()!= null){
            LOGGER.debug("Trainer profile update requested: id= {}, field=lastName",newTrainer.getId());
            newTrainer.setLastName(updatedTrainer.lastName());
        }

        if(updatedTrainer.password()!= null){
            LOGGER.debug("Trainer profile update requested: id= {}, field=password",newTrainer.getId());
            newTrainer.setPassword(updatedTrainer.password());
        }

        if(updatedTrainer.specialization()!= null){
            LOGGER.debug("Trainer profile update requested: id= {}, field=specialization",newTrainer.getId());
            newTrainer.setSpecialization(updatedTrainer.specialization());
        }

        Trainer updated = trainerDao.updateTrainer(username,newTrainer);
        LOGGER.info("Trainer updated correctly with id: {}",updated.getId());
        return updated;
    }

    public Trainer getTrainer(String username){
        Optional<Trainer> query = trainerDao.findByUsername(username);
        if(query.isEmpty()){
            LOGGER.warn("Trainer not found during lookup");
            throw new EntityNotFoundException("Trainer");
        }
        LOGGER.info("Trainer found with id: {}",query.get().getId());
        return query.get();
    }

    @Autowired
    public void setTrainerDao(TrainerDao trainerDao){
        this.trainerDao = trainerDao;
    }

    @Autowired
    public void setUsernameGenerator(UsernameGenerator usernameGenerator){
        this.usernameGenerator = usernameGenerator;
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
