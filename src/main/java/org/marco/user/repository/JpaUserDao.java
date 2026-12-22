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
    public void deleteUser(User user) {
        em.remove(user);
    }

    @Override
    public Boolean isActiveAndTokenNotRevoked(String username, String jti) {
        long rows = em.createQuery("""
            SELECT COUNT(u)
            FROM User u
            WHERE u.username = :username
              AND u.isActive = true
              AND NOT EXISTS (
                  SELECT t.jwtTokenId
                  FROM RevokedToken t
                  WHERE t.jwtTokenId = :jti
              )
        """,Long.class)
                .setParameter("username",username)
                .setParameter("jti",jti)
                .getSingleResult();

        return rows != 0;
    }
}
