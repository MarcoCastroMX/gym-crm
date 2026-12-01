package org.marco.service;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.marco.tools.IdGenerator;
import org.marco.dto.UpdateTraineeRequest;
import org.marco.exception.EntityNotFoundException;
import org.marco.model.Trainee;
import org.marco.repository.TraineeDao;
import org.marco.tools.PasswordGenerator;
import org.marco.tools.UsernameGenerator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Optional;

@Service
public class TraineeService {
    private TraineeDao traineeDao;
    private UsernameGenerator usernameGenerator;
    private IdGenerator idGenerator;
    private PasswordGenerator passwordGenerator;

    private static final Logger LOGGER = LogManager.getLogger();

    public Trainee createTrainee(String firstName, String lastName, LocalDate dateOfBirth, String address){
        long id = idGenerator.nextUserId();
        String username = usernameGenerator.generateValidUsername(firstName,lastName);
        Trainee trainee = new Trainee(id,firstName,lastName, username, passwordGenerator.generatePassword(),dateOfBirth,address);
        Trainee created = traineeDao.createTrainee(trainee);
        LOGGER.info("Trainee created successfully with id: {}",created.getId());
        return created;
    }

    public Trainee updateTrainee(String username, UpdateTraineeRequest updatedTrainee){
        Optional<Trainee> trainee = traineeDao.findByUsername(username);
        if(trainee.isEmpty()){
            LOGGER.warn("Trainee not found during update");
            throw new EntityNotFoundException("Trainee");
        }
        Trainee newTrainee = trainee.get();

        if(updatedTrainee.firstName() != null){
            LOGGER.debug("Trainee profile update requested: id= {}, field=firstName",newTrainee.getId());
            newTrainee.setFirstName(updatedTrainee.firstName());
        }

        if(updatedTrainee.lastName()!= null){
            LOGGER.debug("Trainee profile update requested: id= {}, field=lastName",newTrainee.getId());
            newTrainee.setLastName(updatedTrainee.lastName());
        }

        if(updatedTrainee.password()!= null){
            LOGGER.debug("Trainee profile update requested: id= {}, field=password",newTrainee.getId());
            newTrainee.setPassword(updatedTrainee.password());
        }

        if(updatedTrainee.dateOfBirth()!= null){
            LOGGER.debug("Trainee profile update requested: id= {}, field=dateOfBirth",newTrainee.getId());
            newTrainee.setDateOfBirth(updatedTrainee.dateOfBirth());
        }

        if(updatedTrainee.address()!= null){
            LOGGER.debug("Trainee profile update requested: id= {}, field=address",newTrainee.getId());
            newTrainee.setAddress(updatedTrainee.address());
        }

        Trainee updated = traineeDao.updateTrainee(username,newTrainee);
        LOGGER.info("Trainee updated correctly with id: {}",updated.getId());
        return updated;
    }

    public void deleteTrainee(String username){
        if(traineeDao.findByUsername(username).isEmpty()){
            LOGGER.warn("Trainee not found during deletion");
            throw new EntityNotFoundException("Trainee");
        }
        long id = traineeDao.deleteTrainee(username);
        LOGGER.info("Trainee deleted correctly with id: {}",id);
    }

    public Trainee getTrainee(String username){
        Optional<Trainee> query = traineeDao.findByUsername(username);
        if(query.isEmpty()){
            LOGGER.warn("Trainee not found during lookup");
            throw new EntityNotFoundException("Trainee");
        }
        LOGGER.info("Trainee found with id: {}",query.get().getId());
        return query.get();
    }

    @Autowired
    public void setTraineeDao(TraineeDao traineeDao){
        this.traineeDao = traineeDao;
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


