package org.marco.auth;

import org.marco.user.model.User;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.marco.user.repository.UserDao;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class AuthenticationService {
    private static final Logger LOGGER = LogManager.getLogger(AuthenticationService.class);
    private UserDao userDao;

    public boolean authorize(String username, String password){
        Optional<User> user = userDao.findByUsername(username);
        boolean authorized = user.filter(User::isActive)
                .map(activeUser -> activeUser.getPassword().equals(password))
                .orElse(false);
        if (authorized) {
            LOGGER.debug("Credentials validated");
        } else {
            LOGGER.warn("Authentication rejected: invalid credentials");
        }
        return authorized;
    }

    @Autowired
    public void setUserDao(UserDao userDao){
        this.userDao = userDao;
    }

}
