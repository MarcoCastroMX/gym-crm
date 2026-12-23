package org.marco.revokedToken.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.marco.revokedToken.model.RevokedToken;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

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
    public int deleteAllExpiredTokens(Date cutoff) {
        List<RevokedToken> list = em.createQuery("SELECT t FROM RevokedToken t WHERE t.expiration < :now",RevokedToken.class)
                .setParameter("now",cutoff)
                .getResultList();

        for(RevokedToken token :list){
            em.remove(token);
        }
        return list.size();
    }
}
