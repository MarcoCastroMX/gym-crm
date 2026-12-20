package org.marco.revokedToken.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.util.Date;

@Entity
@Table(name = "Revoked Token")
public class RevokedToken {

    @Id
    @Column(name = "jti")
    private String jwtTokenId;

    @Column(name = "expires_at")
    private Date expiration;

    public RevokedToken(String jwtTokenId, Date expiration) {
        this.jwtTokenId = jwtTokenId;
        this.expiration = expiration;
    }

    public RevokedToken(){}

    public String getJwtTokenId() {
        return jwtTokenId;
    }

    public void setJwtTokenId(String jwtTokenId) {
        this.jwtTokenId = jwtTokenId;
    }

    public Date getExpiration() {
        return expiration;
    }

    public void setExpiration(Date expiration) {
        this.expiration = expiration;
    }
}
