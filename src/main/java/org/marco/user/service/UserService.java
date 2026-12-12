package org.marco.user.service;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.marco.exception.EntityNotFoundException;
import org.marco.user.model.User;
import org.marco.user.repository.JpaUserDao;
import org.marco.tools.PasswordGenerator;
import org.marco.tools.UsernameGenerator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class UserService {
    private JpaUserDao userDao;
    private UsernameGenerator usernameGenerator;
    private PasswordGenerator passwordGenerator;

    private static final Logger LOGGER = LogManager.getLogger();

    public User createUser(String firstName, String lastName){
        String username = usernameGenerator.generateValidUsername(firstName,lastName);
        String password = passwordGenerator.generatePassword();

        User user = new User(firstName,lastName,username,password);
        userDao.save(user);
        LOGGER.info("User created successfully with id: {}", user.getId());
        return user;
    }

    @Transactional
    public User changeUserPassword(String username, String newPassword){
        Optional<User> optionalUser = userDao.findByUsername(username);
        if(optionalUser.isEmpty()){
            throw new EntityNotFoundException("User");
        }

        User user = optionalUser.get();
        user.setPassword(newPassword);
        return user;
    }

    @Autowired
    public void setUserDao(JpaUserDao userDao){
        this.userDao = userDao;
    }

    @Autowired
    public void setUsernameGenerator(UsernameGenerator usernameGenerator){
        this.usernameGenerator = usernameGenerator;
    }

    @Autowired
    public void setPasswordGenerator(PasswordGenerator passwordGenerator){
        this.passwordGenerator = passwordGenerator;
    }
}
