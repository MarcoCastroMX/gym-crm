package org.marco.revokedToken.repository;

import org.marco.revokedToken.model.RevokedToken;

import java.util.Date;

public interface RevokedTokenDao {
    RevokedToken createRevokedToken(RevokedToken token);
    int deleteAllExpiredTokens(Date cutoff);
}
