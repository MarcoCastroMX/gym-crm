package org.marco.revokedToken.repository;

import org.marco.revokedToken.model.RevokedToken;

import java.util.Optional;

public interface RevokedTokenDao {
    RevokedToken createRevokedToken(RevokedToken token);
    Optional<RevokedToken> findByTokenId(String jwtTokenId);
    int deleteAllExpiredTokens();
}
