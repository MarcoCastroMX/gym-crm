package org.marco.auth;

import org.marco.model.User;
import org.marco.repository.UserDao;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class AuthenticationService {
    private UserDao userDao;

    public boolean authorize(String username, String password){
        Optional<User> user = userDao.findByUsername(username);
        return user.map(value -> value.getPassword().equals(password)).orElse(false);
    }

    @Autowired
    public void setUserDao(UserDao userDao){
        this.userDao = userDao;
    }

}
