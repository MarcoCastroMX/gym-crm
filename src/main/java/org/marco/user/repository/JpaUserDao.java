package org.marco.user.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.marco.user.model.User;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class JpaUserDao implements UserDao {

    @PersistenceContext
    private EntityManager em;

    @Override
    public User save(User user) {
        em.persist(user);
        return user;
    }

    @Override
    public Optional<User> findByUsername(String username) {
        return em.createQuery("SELECT u FROM User u WHERE u.username = :username",User.class)
                .setParameter("username",username)
                .getResultList()
                .stream()
                .findFirst();
    }

    @Override
    public TokenAccess findTokenAccess(String username, String jti) {
        return em.createQuery("""
                SELECT CASE
                    WHEN EXISTS (SELECT 1 FROM RevokedToken t WHERE t.jwtTokenId = :jti) THEN 'REVOKED'
                    WHEN u.isActive = true THEN 'ALLOWED'
                    ELSE 'ACCOUNT_UNAVAILABLE'
                END
                FROM User u
                WHERE u.username = :username
                """, String.class)
                .setParameter("username", username)
                .setParameter("jti", jti)
                .getResultList()
                .stream()
                .findFirst()
                .map(TokenAccess::valueOf)
                .orElse(TokenAccess.ACCOUNT_UNAVAILABLE);
    }
}
