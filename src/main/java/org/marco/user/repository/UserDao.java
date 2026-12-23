package org.marco.user.repository;

import org.marco.user.model.User;

import java.util.Optional;

public interface UserDao {
    User save(User user);
    Optional<User> findByUsername(String username);
    TokenAccess findTokenAccess(String username, String jti);

    enum TokenAccess {
        ALLOWED, REVOKED, ACCOUNT_UNAVAILABLE
    }
}
