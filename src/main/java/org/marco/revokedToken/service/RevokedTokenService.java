package org.marco.revokedToken.service;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.marco.revokedToken.model.RevokedToken;
import org.marco.revokedToken.repository.RevokedTokenDao;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.time.Clock;
import org.springframework.scheduling.annotation.Scheduled;

@Service
public class RevokedTokenService {

    private RevokedTokenDao revokedTokenDao;
    private final Clock clock;

    public RevokedTokenService() {
        this(Clock.systemUTC());
    }

    RevokedTokenService(Clock clock) {
        this.clock = clock;
    }

    private static final Logger LOGGER = LogManager.getLogger();

    @Transactional
    public RevokedToken revokedToken(String jti, Date expiresAt){
        requireTokenId(jti);
        if (expiresAt == null) {
            throw new IllegalArgumentException("Token expiration is required");
        }
        RevokedToken token = new RevokedToken(jti,expiresAt);
        revokedTokenDao.createRevokedToken(token);
        return token;
    }

    @Scheduled(fixedDelay = 300000)
    @Transactional
    public void deleteAllExpiredTokens(){
        int number = revokedTokenDao.deleteAllExpiredTokens(Date.from(clock.instant().minusSeconds(60)));
        LOGGER.info("Has been deleted {} expired tokens",number);
    }


    private void requireTokenId(String jti) {
        if (jti == null || jti.isBlank()) {
            throw new IllegalArgumentException("Token ID is required");
        }
    }

    @Autowired
    public void setRevokedTokenDao(RevokedTokenDao revokedTokenDao){
        this.revokedTokenDao = revokedTokenDao;
    }
}
