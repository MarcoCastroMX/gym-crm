package org.marco.user.repository;

import org.marco.user.model.User;

import java.util.Optional;

public interface UserDao {
    User save(User user);
    Optional<User> findByUsername(String username);
    void deleteUser(User user);
    Boolean isActiveAndTokenNotRevoked(String username, String jti);
}
