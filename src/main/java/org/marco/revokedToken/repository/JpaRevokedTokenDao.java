package org.marco.revokedToken.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.marco.revokedToken.model.RevokedToken;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;
import java.util.Optional;

@Repository
public class JpaRevokedTokenDao implements RevokedTokenDao {

    @PersistenceContext
    private EntityManager em;

    @Override
    public RevokedToken createRevokedToken(RevokedToken token) {
        em.persist(token);
        return token;
    }

    @Override
    public Optional<RevokedToken> findByTokenId(String jwtTokenId) {
        return em.createQuery("SELECT t FROM RevokedToken t WHERE t.jwtTokenId = :token",RevokedToken.class)
                .setParameter("token",jwtTokenId)
                .getResultList()
                .stream()
                .findFirst();
    }

    @Override
    public int deleteAllExpiredTokens() {
        Date currentDate = new Date(System.currentTimeMillis());
        List<RevokedToken> list = em.createQuery("SELECT t FROM RevokedToken t WHERE t.expiration < :now",RevokedToken.class)
                .setParameter("now",currentDate)
                .getResultList();

        for(RevokedToken token :list){
            em.remove(token);
        }
        return list.size();
    }
}
