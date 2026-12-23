package org.marco.user.repository;

import org.marco.user.model.User;

import java.util.Optional;

public interface UserDao {
    User save(User user);
    Optional<User> findByUsername(String username);
    Boolean isActiveAndTokenNotRevoked(String username, String jti);
}
