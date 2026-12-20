package org.marco.revokedToken.service;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.marco.revokedToken.model.RevokedToken;
import org.marco.revokedToken.repository.RevokedTokenDao;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.Optional;

@Service
public class RevokedTokenService {

    private RevokedTokenDao revokedTokenDao;

    private static final Logger LOGGER = LogManager.getLogger();

    @Transactional
    public RevokedToken revokedToken(String jti, Date expiresAt){
        if(jti == null || jti.isBlank() || expiresAt == null){
            throw new RuntimeException();
        }
        RevokedToken token = new RevokedToken(jti,expiresAt);
        revokedTokenDao.createRevokedToken(token);
        return token;
    }

    public Boolean isRevoked(String jti){
        if(jti == null || jti.isBlank()){
            throw new RuntimeException();
        }
        Optional<RevokedToken> token = revokedTokenDao.findByTokenId(jti);
        return token.isPresent();
    }

    @Transactional
    public void deleteAllExpiredTokens(){
        int number = revokedTokenDao.deleteAllExpiredTokens();
        LOGGER.info("Has been deleted {} expired tokens",number);
    }


    @Autowired
    public void setRevokedTokenDao(RevokedTokenDao revokedTokenDao){
        this.revokedTokenDao = revokedTokenDao;
    }
}
