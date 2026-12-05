package org.marco.repository;

import org.marco.model.User;

import java.util.Optional;

public interface UserDao {
    User save(User user);
    Optional<User> findByUsername(String username);
    void deleteUser(User user);
}
